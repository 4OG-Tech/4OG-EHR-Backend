<#assign passwordRecoveryLogo = hostPath + passwordRecovery>

<!-- Email Content -->
<div style="text-align: center; padding: 20px;">
    <img src="${passwordRecoveryLogo}" alt="Password Recovery" style="max-width: 100%; height: auto; margin-bottom: 20px;">
</div>

<div style="text-align:center;font-weight:500;font-size: 32px;color: #282828;">
    <b>Password Recovery</b>
</div>

<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>
<div style="color:#282828;font-size: 16px;font-weight: 500;">
    Hello ${name},
</div>
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;text-align: left;">
    You have requested a password recovery for your ${caption} account. <br>
    Go ahead to update your password.
</div>
<br>

<div style="text-align:center;">
    <a href="${activation}" target="_blank" style="text-decoration: none;">
        <button style="background-color: #55cac5; border-radius: 50px; cursor: pointer; border: none; padding: 10px 20px; color: white; font-size: 16px;">
            <b>UPDATE PASSWORD</b>
        </button>
    </a>
</div>

<br>
<hr style="border-radius:3px;border: 0; border-top: 1px solid #d8d8d8;">
<br>
<div style="color:#282828; font-size: 16px;font-weight: 500;">
    You can access ${caption} with the following credentials:
</div>
<br>

<table style="width: 90%; border-collapse: collapse; border: none;font-size:16px;">
    <tbody>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">KDID</td>
            <td style="padding: .5em; border: none;color:#646464;">${kpid}</td>
        </tr>
        <tr style="height: 1.71em; border: none;">
            <td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Email ID</td>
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
    <div style="color:#282828; font-size: 16px;font-weight: 500;">If you did not request this password reset, please ignore this email or contact support.</div>
</div>
<br>
