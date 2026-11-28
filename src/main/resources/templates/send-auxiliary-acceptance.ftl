<#assign registeredImageLogo = hostPath + registeredImage>
<#assign contentChange = "We are pleased to invite you to join ${caption} as a ${role} User.">

<!-- Centered Image -->
<div style="text-align: center;">
    <img src="${registeredImageLogo}" alt="Welcome Image" style="max-width: 100%; height: auto; margin-bottom: 20px;">
</div>

<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;">
    Hello!
</div>
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;text-align: left;">
    ${contentChange}
</div>
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;text-align: left;">
    To proceed, please accept this invitation by clicking the button below:
</div>
<br>

<div style="text-align:center;">
    <a href="${accept}" target="_blank" style="text-decoration: none;">
        <button style="background-color: #55cac5; border-radius: 50px; cursor: pointer; border: none; padding: 10px 20px; color: white; font-size: 16px;">
            <b>ACCEPT INVITATION</b>
        </button>
    </a>
</div>

<br>