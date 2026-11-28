package com.health.common.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.common.dto.AuxiliaryUserDTO;
import com.health.common.dto.UserDropdownListDTO;
import com.health.common.service.CommonService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/search")
public class DoctorUserListController {

	private final CommonService commonService;

    @GetMapping("/users")
    public List<UserDropdownListDTO> getUserDropdown(
            @RequestParam(name = "searchType") String searchType,
            @RequestParam(name = "searchTerm", required = false) String searchTerm,
    	@RequestParam(name = "type", required = false) String type){
        
        return commonService.getUserListForDropdown( searchType, searchTerm,type);
    }
    
    @GetMapping("/auxiliary-users")
    public List<AuxiliaryUserDTO> getAuxiliaryUsers(
            @RequestParam (name = "type")String type,
            @RequestParam(name = "search" , required = false) String search) {
        return commonService.getAuxiliaryUsers(type, search);
    }

}