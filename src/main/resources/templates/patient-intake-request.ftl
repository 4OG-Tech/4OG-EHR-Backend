<#assign appointmentImageLogo = hostPath + appointmentImage>

<!-- Email Content -->
<div style="text-align: center; padding: 20px;">
    <img src="${appointmentImageLogo}" alt="Appointment Request" style="max-width: 100%; height: auto; margin-bottom: 20px;">
</div>

<div style="text-align:center;font-weight:500;font-size: 32px;color: #282828;">
    <b>Appointment Requested!</b>
</div>

<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;">
    Hello Admin Account,
</div>
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;text-align: left;">
    A new patient has requested an appointment through the intake process. Details are as follows:
</div>
<br>

<table style="width: 90%; border-collapse: collapse; border: none;font-size:16px;">
    <tbody>
        <tr>
            <td style="padding: .5em; color: #646464; font-weight: bold;">KPiD</td>
            <td style="padding: .5em; color:#646464;">${kpid}</td>
        </tr>
        <tr>
            <td style="padding: .5em; color: #646464; font-weight: bold;">Date</td>
            <td style="padding: .5em; color:#646464;">${appointmentDate}</td>
        </tr>
        <tr>
            <td style="padding: .5em; color: #646464; font-weight: bold;">Time</td>
            <td style="padding: .5em; color:#646464;">${appointmentTime}</td>
        </tr>
        <tr>
            <td style="padding: .5em; color: #646464; font-weight: bold;">Patient Name</td>
            <td style="padding: .5em; color:#646464;">${patientName}</td>
        </tr>
    </tbody>
</table>

<br>
<hr style="border-radius:3px;border: 0; border-top: 1px solid #d8d8d8;">
<br>

<div style="font-size: 16px;font-weight: 500;">
    Stay connected with us for:
    <ul>
        <li>Regular Reports</li>
        <li>Fixing Appointments with Well-known Specialists / Family Doctors</li>
        <li>Anywhere & Any-time usage on various devices</li>
    </ul>
</div>

<hr style="border-radius:3px;border: 0; border-top: 1px solid #d8d8d8;">
<br>

<div style="font-size: 12px; color: #888;">
    This message is sent to [insert Mail ID]. Please log in to change your notification preference.<br>
    We do not ask or transmit sensitive information over email. If you find any such attempt please report it to the support team.<br>
    For further questions, contact us at <a href="mailto:support@75health.com">support@75health.com</a> or visit 
    <a href="https://www.75health.com">www.75health.com</a>.
</div>

<br>
<div style="font-size: 12px; color: #888;">&copy; 75Health</div>
