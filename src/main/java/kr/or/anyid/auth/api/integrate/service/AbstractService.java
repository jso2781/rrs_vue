package kr.or.anyid.auth.api.integrate.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;

import org.bouncycastle.asn1.ASN1Encodable;
import org.bouncycastle.asn1.ASN1InputStream;
import org.bouncycastle.asn1.ASN1ObjectIdentifier;
import org.bouncycastle.asn1.ASN1Sequence;
import org.bouncycastle.asn1.ASN1Set;
import org.bouncycastle.asn1.DEROctetString;
import org.bouncycastle.asn1.DERUTF8String;
import org.bouncycastle.asn1.DLSequence;
import org.bouncycastle.asn1.DLTaggedObject;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.CertificatePolicies;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.GeneralNames;
import org.bouncycastle.asn1.x509.PolicyInformation;
import org.bouncycastle.asn1.x509.TBSCertificate;
import org.springframework.context.ApplicationContext;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import kr.or.anyid.auth.AnyidAuth;
import kr.or.anyid.auth.utils.AnyIDUtils;

public abstract class AbstractService {

	protected InputStream kdistApiStream;
	
	protected String settingPath = "";
	
	public void init(ApplicationContext applicationContext) {
		URL urlRes = applicationContext.getClass().getClassLoader().getResource("");
		if(null != urlRes) {
			// jar
			if(-1 == urlRes.getPath().indexOf("!")) {
				String path = urlRes.getPath();
				path = path.replaceAll("file:/", "");
				path = path.substring(path.indexOf(":") - 1, path.length());
				if(path.endsWith(File.separator)) path = path.substring(0, path.length() - 1);
				settingPath = path;
				//C:/sts4/anyid-sts4-vue-irs/target/classes/
			}
		}
		
		try {
			kdistApiStream = new FileInputStream(new File(kr.or.anyid.adaptor.core.utils.PropertiesManager.kdistConfigPath));
		} catch (FileNotFoundException e) {
		
		} catch (IOException e) {
			
		}
		
		if(null == kdistApiStream) kdistApiStream = applicationContext.getClass().getClassLoader().getResourceAsStream("META-INF/resources/kdist/kdist-api.json");
	}
	
	public TBSCertificate extractCertificate(String signData) {
		TBSCertificate result = null;
		try {
			//byte[] hex = hexToBin(signData);
			byte[] hex = java.util.Base64.getDecoder().decode(
				signData
					.replace('-', '+')
					.replace('_', '/')
			);
			
			ASN1InputStream asn1InputStream = new org.bouncycastle.asn1.ASN1InputStream(hex);
			org.bouncycastle.asn1.ASN1Object asn1Object = asn1InputStream.readObject();
			org.bouncycastle.asn1.cms.ContentInfo contentInfo = org.bouncycastle.asn1.cms.ContentInfo.getInstance(asn1Object);
			org.bouncycastle.asn1.cms.SignedData signedData = org.bouncycastle.asn1.cms.SignedData.getInstance(contentInfo.getContent());
			
			// 인증서 셋
			ASN1Set asn1Set = signedData.getCertificates();
			// 맨마지막 인증서 
			ASN1Encodable asn1Encodable = asn1Set.getObjectAt(asn1Set.size() - 1);
			if (asn1Encodable instanceof ASN1Sequence) {
				ASN1Sequence asn1Sequence = (ASN1Sequence)asn1Encodable;
				result = TBSCertificate.getInstance(asn1Sequence.getObjectAt(0));
			}
			// for 문...
		} catch(Exception exception) {
			return result;
		}
		
		return result;
	}
	
	public TBSCertificate extractCertificate(AnyidAuth anyidcert, String signData) {
		TBSCertificate result = null;
		try {
			Pattern pattern = Pattern.compile("^[0-9a-fA-F]+$");
			Matcher matcher = pattern.matcher(signData);
			byte[] hex = (matcher.find()) ? anyidcert.hexToBin(signData) : java.util.Base64.getDecoder().decode(signData .replace('-','+').replace('_', '/'));

			ASN1InputStream asn1InputStream = new org.bouncycastle.asn1.ASN1InputStream(hex);
			org.bouncycastle.asn1.ASN1Object asn1Object = asn1InputStream.readObject();
			org.bouncycastle.asn1.cms.ContentInfo contentInfo = org.bouncycastle.asn1.cms.ContentInfo.getInstance(asn1Object);
			org.bouncycastle.asn1.cms.SignedData signedData = org.bouncycastle.asn1.cms.SignedData.getInstance(contentInfo.getContent());

			// 인증서 셋
			ASN1Set asn1Set = signedData.getCertificates();
			// 맨마지막 인증서
			ASN1Encodable asn1Encodable = asn1Set.getObjectAt(asn1Set.size() - 1);
			if (asn1Encodable instanceof ASN1Sequence) {
				ASN1Sequence asn1Sequence = (ASN1Sequence)asn1Encodable;
				result = TBSCertificate.getInstance(asn1Sequence.getObjectAt(0));
			}
		} catch(Exception exception) {
			return result;
		}

		return result;
	}
	
	public DLSequence extractSubjectAltName(TBSCertificate tbsCertificate) {
		DLSequence result = null;
		
		org.bouncycastle.asn1.x509.Extensions extensions = tbsCertificate.getExtensions();
		org.bouncycastle.asn1.x509.Extension extension = extensions.getExtension(new ASN1ObjectIdentifier("2.5.29.17"));
		for (GeneralName generalName : GeneralNames.getInstance(extension.getParsedValue()).getNames()) {
			if (generalName.getTagNo() == GeneralName.otherName) {
				DLSequence generalSequence = (DLSequence)generalName.getName();
				//검증해야 하면 필요
				//if(1 <= generalSequence.size()) {
					// oid 1.2.410.200004.10.1.1
				//}
				if(2 <= generalSequence.size()) {
					DLTaggedObject dlTaggedObject = (DLTaggedObject)generalSequence.getObjectAt(1);
					result = (DLSequence)dlTaggedObject.getObject();
				}
			}
		}
		
		return result;
	}
	
	public String extractVid(DLSequence dlNames) {
		String result = null;
		
		if(2 <= dlNames.size()) {
			DLSequence dlVids = (DLSequence)dlNames.getObjectAt(1);
			if(1 <= dlVids.size()) {
				DLSequence dlVida = (DLSequence)dlVids.getObjectAt(0);
				if(2 <= dlVida.size()) {
					// dlVido
					//검증해야 하면 필요
					//ASN1ObjectIdentifier oid = (ASN1ObjectIdentifier)dlVida.getObjectAt(0);
					DLSequence dlVido = (DLSequence)dlVida.getObjectAt(1);
					if(2 <= dlVido.size()) {
						//검증해야 하면 필요
						//DLSequence dlOids = (DLSequence)dlVido.getObjectAt(0);
						//System.out.println("" + dlOids.toString());
						DLTaggedObject dlTOid = (DLTaggedObject)dlVido.getObjectAt(1);
						DEROctetString vidOctet = (DEROctetString)dlTOid.getObject();
						result = AnyIDUtils.binToHex(vidOctet.getOctets());
					}
					
				}
			}
		}
		
		return result;
	}
	
	public String extractRealName(DLSequence dlNames) {
		String result = null;
		
		// 0 oid
		if(2 <= dlNames.size()) {
			DERUTF8String derUTF8String = (DERUTF8String)dlNames.getObjectAt(0);
			result = derUTF8String.getString();
		}
		
		return result;
	}
	
	
	public String extractPolicy(TBSCertificate tbsCertificate) {
		String result = "";
		
		org.bouncycastle.asn1.x509.Extensions extensions = tbsCertificate.getExtensions();
		org.bouncycastle.asn1.x509.Extension extension = extensions.getExtension(new ASN1ObjectIdentifier("2.5.29.32"));
		for (PolicyInformation policyInformation : CertificatePolicies.getInstance(extension.getParsedValue()).getPolicyInformation()) {
			result = String.format("%s%s", policyInformation.getPolicyIdentifier().getId(), (0 < result.length() ? ("," + result) : result));
		}
		
		return result;
	}
	
	public String extractSubjectDn(TBSCertificate tbsCertificate) {
		String result = "";
		X500Name x500Name = tbsCertificate.getSubject();
		for(org.bouncycastle.asn1.x500.RDN rdn : x500Name.getRDNs()) {
			org.bouncycastle.asn1.ASN1ObjectIdentifier id = rdn.getFirst().getType();
			String type = "";
			if(id.equals(org.bouncycastle.asn1.x500.style.BCStyle.CN)) {
				type = "cn";
			} else if(id.equals(org.bouncycastle.asn1.x500.style.BCStyle.OU)) {
				type = "ou";
			} else if(id.equals(org.bouncycastle.asn1.x500.style.BCStyle.O)) {
				type = "o";
			} else if(id.equals(org.bouncycastle.asn1.x500.style.BCStyle.L)) {
				type = "l";
			} else if(id.equals(org.bouncycastle.asn1.x500.style.BCStyle.ST)) {
				type = "st";
			} else if(id.equals(org.bouncycastle.asn1.x500.style.BCStyle.C)) {
				type = "c";
			}
			result = String.format("%s=%s%s", type, rdn.getFirst().getValue().toString(), (0 < result.length() ? ("," + result) : result));
		}
		return result;
	}
	
	//Access Token api 호출
	protected Map<String, Object> getAccessToken(Properties props, String tokenUrl, HttpURLConnection con, OutputStream os) throws Exception{
		
		Map<String, Object> result;
		
		String data = "client_secret=" + props.getProperty("clientSecret") +
			"&scope=" + props.getProperty("scope") +
			"&grant_type=" + props.getProperty("grantType") +
			"&server_id=" + props.getProperty("serverId") +
			"&reissue=" + props.getProperty("reissue");
		
		URL url = new URL(tokenUrl);
		if(url.getProtocol().equals("https")){
			SSLContext sc = SSLContext.getInstance("TLS");
			sc.init(null, null, new SecureRandom());
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
			con = (HttpsURLConnection) url.openConnection();
		}else{
		  con = (HttpURLConnection) url.openConnection();
		}
		
		con.setDoOutput(true);
		con.setRequestMethod("POST");
		con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
		//con.setRequestProperty("client_id", clientId);
		con.setRequestProperty("client_id", props.getProperty("clientId"));
		os = con.getOutputStream();
		os.write(data.getBytes());
		os.flush();
	  
		ObjectMapper objectMapper = new ObjectMapper();
		int responseCode = con.getResponseCode();
		if (responseCode == 200) {  // 성공적인 응답 확인
			BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
			StringBuilder res = new StringBuilder();
			String line;
			while ((line = reader.readLine()) != null) {
			  res.append(line);
			}
			reader.close();
			result = objectMapper.readValue(res.toString(), Map.class);
			
		} else {
			//System.out.println("HTTP 오류 코드: " + responseCode);
			BufferedReader errorReader = new BufferedReader(new InputStreamReader(con.getErrorStream()));
			String line;
			StringBuilder errorResponse = new StringBuilder();
			while ((line = errorReader.readLine()) != null) {
				errorResponse.append(line);
			}
			errorReader.close();
			//System.out.println("Error Response: " + errorResponse.toString());
			result = objectMapper.readValue(errorResponse.toString(), Map.class);
		}
		con.disconnect();
		return result;
	}
	
	public String clientIP(HttpServletRequest request) {
		return AnyIDUtils.clientIP(request);
	}
	
	public Properties loadProperties(InputStream inputStream) {
		return AnyIDUtils.loadProperties(inputStream);
	}
}
