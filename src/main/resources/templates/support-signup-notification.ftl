<#-- support-signup-notification.ftl -->
<#assign registeredImageLogo = hostPath + registeredImage>
<#assign headerColor = "#55cac5">
<#assign borderColor = "#d8d8d8">

<!-- Subject -->
<br>

<!-- Logo -->
<div style="text-align:center;">
    <img src="${registeredImageLogo}" alt="75Health Logo" style="max-width:180px; height:auto;">
</div>

<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>

<div style="color:#282828;font-size:16px;font-weight:500;">
    Hi Support Team,
</div>
<br>

<div style="color:#282828;font-size:16px;font-weight:500;">
    A new 75Health account has been created. Details are below:
</div>
<br>

<!-- Table -->
<table style="width: 95%; border-collapse: collapse; font-size:16px; margin:auto;">
    <tbody>
        <tr>
            <td style="padding: .7em; font-weight:bold; color:#646464;">Email</td>
            <td style="padding: .7em; color:#646464;">${toEmail}</td>
        </tr>
        <tr>
            <td style="padding: .7em; font-weight:bold; color:#646464;">Name</td>
            <td style="padding: .7em; color:#646464;">${name}</td>
        </tr>
        <tr>
            <td style="padding: .7em; font-weight:bold; color:#646464;">KPiD</td>
            <td style="padding: .7em; color:#646464;">${kpid}</td>
        </tr>
    </tbody>
</table>

<br>
<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>
