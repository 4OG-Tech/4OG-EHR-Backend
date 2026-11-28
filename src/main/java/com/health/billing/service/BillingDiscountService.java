package com.health.billing.service;

import com.health.billing.dto.DiscountRequestDTO;
import com.health.billing.dto.ProductDiscountDTO;
import com.health.billing.dto.ProductDiscountRequestDTO;
import com.health.model.entity.DiscountTax;
import com.health.model.entity.InvoiceItem;
import com.health.model.entity.Product;
import com.health.billing.repository.DiscountTaxRepository;
import com.health.billing.repository.InvoiceItemRepository;
import com.health.common.service.CommonService;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.settings.repository.ProductRepository;
import com.health.util.CurrentUserUtils;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BillingDiscountService {

    private final ProductRepository productRepo;
    private final DiscountTaxRepository discountRepo;
	private final CommonService commonService;	
	private final InvoiceItemRepository invoiceItemRepository;
	private final InvoiceService invoiceService;
	private final PaymentService paymentService;

	public List<ProductDiscountRequestDTO> getProductDiscounts( 
            String description) {
		
		String partyIdFrom = CurrentUserUtils.getParentId();
		
		return productRepo.findProductAndDiscounts(
					partyIdFrom,
	                description);
    }

    @Transactional
    public Product saveProduct(ProductDiscountDTO dto) {
        Product product = new Product();
        String partyIdFrom = CurrentUserUtils.getParentId();
        
        String generatedProductId = commonService.getNextSequenceValue("PRODUCT_ID");	       	
        product.setProductId(generatedProductId);
        product.setDescription(dto.getDescription());
        if (dto.getFixedAmount() != null) {
            product.setFixedAmount(new BigDecimal(dto.getFixedAmount()));
        }
        product = productRepo.save(product);

        DiscountTax discount = new DiscountTax();
        String discountCodeId = commonService.getNextSequenceValue("DISCOUNT_CODE_ID");	
        discount.setDiscountCodeId(discountCodeId);
        discount.setHospitalPartyId(partyIdFrom);
        discount.setDiscount(dto.getDiscount());
        discount.setProduct(product);
        discountRepo.save(discount);

        return product;
    }


    public Product updateProduct(String id, ProductDiscountDTO dto) {
        Optional<Product> optionalProduct = productRepo.findById(id);
        if (optionalProduct.isEmpty()) {
            throw new RuntimeException("Product not found with id: " + id);
        }

        Product product = optionalProduct.get();
        product.setDescription(dto.getDescription());
        product.setFixedAmount(new BigDecimal(dto.getFixedAmount()));
        productRepo.save(product);

        DiscountTax discountTax = discountRepo.findByProductId(product.getProductId())
        	    .orElseThrow(() -> new RuntimeException("Discount not found"));

        discountTax.setDiscount(dto.getDiscount());
        discountRepo.save(discountTax);

        return product;
    }

    @Transactional
    public void deleteProduct(String id) {
        discountRepo.deleteByProduct_ProductId(id);
        productRepo.deleteById(id);
    }
    
    @Transactional
    public Map<String, Object> applyDiscount(DiscountRequestDTO request){
    	Map<String, Object> response = new HashMap<>();
    	
    	String invoiceId = request.getInvoiceId();
    	
    	if(invoiceId.isEmpty()) {
    		throw new GlobalException(ResponseMessage.MISSING_PARAM);
    	}
    			
    	List<Map<String, Object>> invoiceAmount = invoiceItemRepository.getInvoiceAmount(invoiceId);
    	float amount = 0f;

    	for (Map<String, Object> invoiceAmt : invoiceAmount) {
    	    Object quantityObj = invoiceAmt.get("quantity");
    	    Object amountObj = invoiceAmt.get("amount");

    	    if (quantityObj != null && amountObj != null) {
    	        float quantity = ((Number) quantityObj).floatValue();
    	        float itemAmount = ((Number) amountObj).floatValue();
    	        amount += quantity * itemAmount;
    	    }
    	}
        	
    
    	if ("P".equalsIgnoreCase(request.getDiscount())) {    	  
    		amount = -((amount / 100f) * request.getAmount().floatValue());
    	} else if ("F".equalsIgnoreCase(request.getDiscount())) {    	    
    	    float fixedDiscount = request.getAmount().floatValue();
    	    if (amount >= fixedDiscount) {
    	    	amount = -fixedDiscount;
    	    } else {
    	        throw new GlobalException(ResponseMessage.INVOICE_DUE);
    	    }
    	}
    	
    	BigDecimal finalBDAmount = BigDecimal.valueOf(Math.round(amount * 100f) / 100f); // rounded to 2 decimals

			
		double invoiceTotal = invoiceService.getInvoiceTotal(invoiceId);
		double paymentTotal = paymentService.getPaymentTotal(invoiceId);
		double taxTotal = invoiceService.getTaxTotal(invoiceId);
		double discountTotal = invoiceService.getDiscountTotal(invoiceId);
		double stripeFeeTotal = invoiceService.getStripeFeeTotal(invoiceId);
				
		double dueAmount = invoiceTotal + taxTotal + stripeFeeTotal - paymentTotal + discountTotal + amount;

		
		if(dueAmount < 0) {
			throw new GlobalException(ResponseMessage.INVOICE_DUE);
		}
		
		InvoiceItem  invoiceItem = new InvoiceItem();
		
		invoiceItem.setFixedAmount(request.getAmount());
		invoiceItem.setAmount(finalBDAmount);
		invoiceItem.setQuantity(request.getQuantity());
		invoiceItem.setDescription(request.getDescription());
		invoiceItem.setDiscount(request.getDiscount());
		invoiceItem.setProductListId(request.getProductListId());	
		invoiceItem.setInvoiceId(invoiceId);
		String invoiceSeqId = request.getInvoiceSeqId();
		if(invoiceSeqId.isEmpty()) {
			invoiceSeqId = commonService.getNextSequenceValue("INVOICE_ITEM_SEQ_ID");	
			invoiceItem.setInvoiceItemSeqId(invoiceSeqId);
			invoiceItem.setInvoiceItemCodeId(request.getCodeId());
			invoiceItem.setInvoiceItemCodePointId(request.getCodePointId());
			invoiceItem.setInvoiceItemCodeType(request.getCodeType());
		}else {
			invoiceItem.setInvoiceItemSeqId(invoiceSeqId);
		}
		
		invoiceItem = invoiceItemRepository.save(invoiceItem);
		
		
		response.put("rows", invoiceItem);
		response.put("invoiceAmount", invoiceService.getInvoiceTotal(invoiceId));
		response.put("paymentAmount", paymentService.getPaymentTotal(invoiceId));
		response.put("discountAmount", invoiceService.getDiscountTotal(invoiceId));
		response.put("stripeFeeAmount", invoiceService.getStripeFeeTotal(invoiceId));
		response.put("taxAmount", invoiceService.getTaxTotal(invoiceId));
    	
    	return response;
    }
    
}
