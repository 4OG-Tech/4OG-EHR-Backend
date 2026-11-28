<div style="text-align:center;font-weight:500;font-size: 32px;color: #282828;">
	<b>Prescription Details</b>
</div>

<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;">
	Hello ${patientFirstName} ${patientLastName} (${patientPartyId}),
</div>
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;text-align: left;">
	${doctorName} has sent your Prescription details to the following Pharmacy:
</div>
<br>

<table style="width: 90%; border-collapse: collapse; border: none; font-size: 16px;">
	<tbody>
		<tr style="height: 1.71em; border: none;">
			<td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Name</td>
			<td style="padding: .5em; border: none;">${pharmacyName}</td>
		</tr>
		<tr style="height: 1.71em; border: none;">
			<td style="padding: .5em; color: #646464; font-weight: bold; border: none; vertical-align: baseline;">Contact</td>
			<td style="padding: .5em; border: none;">${contactNumber}</td>
		</tr>
	</tbody>
</table>

<br>
<hr style="border-radius:3px; border: 0; border-top: 1px solid #d8d8d8;">
<br>

<div style="color:#646464; font-size: 16px; font-weight: 500;">
	For further details about the test order, log on to
	<a target="_blank" style="text-decoration: none; color: #646464;" href=${hostPath}>www.75health.com</a>.
</div>
