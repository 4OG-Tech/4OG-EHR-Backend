<#assign brandLogo = hostPath + appLogo>
<#assign background = hostPath + emailBgImage>
<#assign facebookLogo = hostPath + facebook>
<#assign instagramLogo = hostPath + instagram>
<#assign linkedinLogo = hostPath + linkedin>
<#assign twitterLogo = hostPath + twitter_X>
<#assign youtubeLogo = hostPath + youtube>

<body style="color: #666; width: 100%; background-image: url('${background}'); background-size: cover; margin: 0; padding: 0;">
    <!-- Header Logo -->
    <div style="text-align: center; padding: 20px;">
        <img style="margin: 1.5em; max-height: 4em; width: 241px;" src="${brandLogo}" alt="Company Logo">
    </div>

    <div style="color: #666; background-color: white; width: 100%; max-width: 46em; margin: 0 auto; border-radius: 10px; 
                border: 1px solid #d8d8d8; padding: 20px; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);">
        <div style="padding: 1em 3em;">
            ${content}
        </div>

        <!-- Footer -->
        <div style="background-color: #282828; font-size: 80%; border-radius: 10px; text-align: center; padding: 15px; color: #b1b1b1;">
            <p style="margin: 10px 0; font-size: 12px; line-height: 1.5; color: #color: #b1b1b1;">
			    This message is sent to <strong>${toEmail}</strong>. Please log in to change your notification preference. 
			    We do not ask or transmit sensitive information over email. If you find any such attempt, please report it to the support team. 
			    For further questions, contact us at 
			    <a href="mailto:support@75health.com" style="color: #b1b1b1; text-decoration: underline;">support@75health.com</a> 
			    or visit <a href="https://www.75health.com" target="_blank" style="color: #b1b1b1; text-decoration: underline;">www.75health.com</a>.
			</p>


            <!-- Social Media Icons -->
            <div style="padding: 10px; margin-top:10px;">
                <a href="https://www.facebook.com/75Health" target="_blank">
                    <img src="${facebookLogo}" alt="Facebook" style="width: 30px; height: 30px; margin: 0 5px;">
                </a>
                <a href="https://www.instagram.com/75health/" target="_blank">
                    <img src="${instagramLogo}" alt="Instagram" style="width: 30px; height: 30px; margin: 0 5px;">
                </a>
                <a href="https://www.linkedin.com/in/75health" target="_blank">
                    <img src="${linkedinLogo}" alt="LinkedIn" style="width: 30px; height: 30px; margin: 0 5px;">
                </a>
                <a href="https://twitter.com/75Health" target="_blank">
                    <img src="${twitterLogo}" alt="Twitter" style="width: 30px; height: 30px; margin: 0 5px;">
                </a>
                <a href="https://www.youtube.com/channel/UCu31SqFSvmBvDyoR7Tf_mnA" target="_blank">
                    <img src="${youtubeLogo}" alt="YouTube" style="width: 30px; height: 30px; margin: 0 5px;">
                </a>
            </div>

            <div style="color: #b0b0b0; margin-top: 10px;">
                © ${.now?string("yyyy")} Kaaspro Inc.
            </div>
        </div>
    </div>
</body>
