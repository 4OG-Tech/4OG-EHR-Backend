<!-- Lab Order Title -->
<div style="text-align:center;font-weight:500;font-size: 32px;color: #282828;">
    <b>Lab Order</b>
</div>

<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;">
    Hello ${labName},
</div>
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;text-align: left;">
    The Patient information and Lab Order details from ${doctorName} for ${patientName}( ${patientPartyId} ) are as follows:
</div>
<br>

<table style="width: 90%; border-collapse: collapse; border: none;font-size:16px;">
    <tbody>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Patient Details</td>
             <td style="padding: .5em; color: #646464;">
                ${patientName}<br>
                ${patientPartyId}<br>
                <#if patientAge?? && patientAge != "-">${patientAge}<br></#if>
                <#if patientGender != "-">${patientGender}</#if>
            </td>
        </tr>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Doctor Contact Details</td>
            <td style="padding: .5em; border: none;color:#646464;">
                ${doctorName}<br>${doctorMobileNumber}
            </td>
        </tr>
    </tbody>
</table>

<br>
<hr style="border-radius:3px;border: 0; border-top: 1px solid #d8d8d8;">
<br>
<div style="color:#282828;  font-size: 16px;font-weight: 500;">Lab Order Details</div>
<br>
<#if labOrderList?? && labOrderList?size gt 0>
    <ul>
    <#list labOrderList as labItem>
        <li>${labItem}</li>
    </#list>
    </ul>
</#if>


<br>
<hr style="border-radius:3px;border: 0; border-top: 1px solid #d8d8d8;">
<br>

<div style="color:#646464;  font-size: 16px;font-weight: 500;">
    For any further information kindly contact the Hospital.
</div>
