<#assign referredImageLogo = hostPath + referredImage>

<!-- Title -->
<div style="text-align: center;">
    <img src="${referredImageLogo}" alt="Referred Doctor Image" style="max-width: 100%; height: auto; margin-bottom: 20px;">
</div>

<div style="text-align:center;font-weight:500;font-size: 32px;color: #282828;">
    <b>Patient Referral</b>
</div>

<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;">
    Hello ${referredToDoctorName},
</div>
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;text-align: left;">
    A patient has been referred to you. Below are the details:
</div>
<br>

<table style="width: 90%; border-collapse: collapse; border: none; font-size: 16px;">
    <tbody>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">UHID</td>
            <td style="padding: .5em; border: none; color: #646464;">${uhid}</td>
        </tr>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Patient Name</td>
            <td style="padding: .5em; border: none; color: #646464;">${patientName}</td>
        </tr>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Referrer</td>
            <td style="padding: .5em; border: none; color: #646464;">${referredByDoctorName}</td>
        </tr>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Description</td>
            <td style="padding: .5em; border: none; color: #646464;">${description}</td>
        </tr>
    </tbody>
</table>

<br>
<hr style="border-radius:3px; border: 0; border-top: 1px solid #d8d8d8;">
<br>

<div style="font-size: 16px; font-weight: 500;">
    <div style="color: #282828;">Please login to the system to view more details or take action.</div>
</div>
<br>