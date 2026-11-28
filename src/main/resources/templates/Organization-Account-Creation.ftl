<#assign registeredImageLogo = hostPath + registeredImage>
<#assign contentChange = "Your ${caption} account has been created successfully! Enjoy your 14 days free trial. Go ahead to activate your account.">

<#if account == "revoke">
    <#assign userLabel = "New Email ID">
<#else>
    <#assign userLabel = "Email ID">
</#if>

<#if account != "revoke">

	<!-- Centered Image -->
    <div style="text-align: center;">
        <img src="${registeredImageLogo}" alt="Welcome Image" style="max-width: 100%; height: auto; margin-bottom: 20px;">
    </div>

    <div style="text-align:center;font-weight:500;font-size: 32px;color: #282828;">
        <b>Welcome Aboard!</b>
    </div>
</#if>
<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>
<div style="color:#282828;font-size: 16px;font-weight: 500;">
    Hello ${name},
</div>
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;text-align: left;">${contentChange}</div>
<br>

<#if account == "revoke">
    <div style="text-align:center;">
        <a href="${deactivation}" target="_blank" style="text-decoration: none;">
            <button style="background-color: #55cac5; border-radius: 50px; cursor: pointer; border: none; padding: 10px 20px; color: white; font-size: 16px;">
                <b>Click here ACCOUNT</b>
            </button>
        </a>
    </div>
<#else>
    <div style="text-align:center;">
        <a href="${activation}" target="_blank" style="text-decoration: none;">
            <button style="background-color: #55cac5; border-radius: 50px; cursor: pointer; border: none; padding: 10px 20px; color: white; font-size: 16px;">
                <b>ACTIVATE ACCOUNT</b>
            </button>
        </a>
    </div>
</#if>

<br>
<hr style="border-radius:3px;border: 0; border-top: 1px solid #d8d8d8;">
<br>
<div style="color:#282828; font-size: 16px;font-weight: 500;">You can access ${caption} with the following credentials after activation:</div>
<br>

<table style="width: 90%; border-collapse: collapse; border: none;font-size:16px;">
    <tbody>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">KDID</td>
            <td style="padding: .5em; border: none;color:#646464;">${kpid}</td>
        </tr>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">${userLabel}</td>
            <td style="padding: .5em; border: none;">
                <a style="color: #646464; text-decoration: none;">${toEmail}</a>
            </td>
        </tr>
    </tbody>
</table>

<br>
<hr style="border-radius:3px;border: 0; border-top: 1px solid #d8d8d8;">
<br>
<div style="font-size: 16px;font-weight: 500;">
    <div style="color:#282828; font-size: 16px;font-weight: 500;">Thanks for showing interest in ${caption}! We offer:</div>
    <ul style="color: #646464;">
        <li>Cloud-based practice management</li>
        <li>Electronic Health Records</li>
        <li>Patient Communication services</li>
    </ul>
</div>
<br>
