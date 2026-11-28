
<div style="text-align:center;font-weight:500;font-size: 32px;color: #282828;">
	<b>You have been Referred!</b>
</div>

<hr style="border-radius:3px;border: 0; border-top: 4px solid #55cac5;">
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;">
	Hello ${patientName},
</div>
<br>

<div style="color:#282828;font-size: 16px;font-weight: 500;text-align: left;">
	You have been referred, the details are as follows:
</div>
<br>

<table style="width: 90%; border-collapse: collapse; border: none; font-size:16px;">
	<tbody>
		<tr style="height: 1.71em; border: none;">
			<td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Referrer</td>
			<td style="padding: .5em; border: none; color: #646464;">
				${referredByDoctorName}
			</td>
		</tr>
		<tr style="height: 1.71em; border: none;">
			<td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Referent</td>
			<td style="padding: .5em; border: none; color: #646464;">
				${referredToDoctorName}
			</td>
		</tr>
		<tr style="height: 1.71em; border: none;">
			<td style="padding: .5em; color: #646464; font-weight: bold; border: none;">Description</td>
			<td style="padding: .5em; border: none; color: #646464;">
				${description}
			</td>
		</tr>
	</tbody>
</table>

<br>
<hr style="border-radius:3px;border: 0; border-top: 1px solid #d8d8d8;">
<br>

<div style="color:#646464;font-size: 16px;font-weight: 500;text-align: left;">
	For more information, Log on to ${hostPath}
</div>
