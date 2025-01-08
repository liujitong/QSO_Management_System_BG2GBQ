package xyz.mlxkj.hamlogbook_server.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeUtility;
import java.io.UnsupportedEncodingException;


@Component
public class EmailUtil {

    @Autowired
    JavaMailSender sender;

    public boolean sendEmail(String to, String subject, String text) throws UnsupportedEncodingException, AddressException {
        if (to == null || to.isEmpty()) {
            throw new AddressException("Recipient address is invalid or empty");
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(MimeUtility.encodeText("BG2GBQ通联日志管理系统后台程序") + "<bg2gbq@mlxkj.xyz>");
            message.setTo(to);
            message.setSubject("【BG2GBQ的通联日志管理系统】" + subject);
            message.setText(text);
            sender.send(message);
            return true;
        } catch (MailSendException e) {
            return false;
        }
    }

}
