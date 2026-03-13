package kr.or.anyid.auth.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

import jakarta.servlet.http.HttpServletRequest;

public class AnyIDUtils {
	
	public static String binToHex(byte[] bytes){ 
		StringBuilder sb = new StringBuilder(); 
		for(byte b : bytes){ 
			sb.append(String.format("%02x", b&0xff)); 
		} 
		return sb.toString(); 
	}
	
	public static String clientIP(HttpServletRequest request) {
		String ip = request.getHeader("X-Forwarded-For");

		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("Proxy-Client-IP");
		}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("WL-Proxy-Client-IP");
		}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("HTTP_CLIENT_IP");
		}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("HTTP_X_FORWARDED_FOR");
		}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getRemoteAddr();
		}

		return ip;
	}
	
	public static Properties loadProperties(InputStream inputStream) {
		Properties props = new Properties();
		try{
			props.load(inputStream);
		} catch(java.io.FileNotFoundException e){
			System.err.println("FileNotFoundException error");
		} catch(java.lang.NullPointerException e){System.err.println("NullPointerException error");}catch(Exception e){
			System.err.println("props Not Found");
		}
		return	props;
	}
	
	public static String imgToStr(java.awt.image.BufferedImage image, String type) throws Exception {
		String result = null;
		java.io.ByteArrayOutputStream byteArrayOutputStream = new java.io.ByteArrayOutputStream();
		try {
			javax.imageio.ImageIO.write(image, type, byteArrayOutputStream);
			byte[] fileContent = byteArrayOutputStream.toByteArray();
			java.util.Base64.Encoder encoder = java.util.Base64.getEncoder();
			result = encoder.encodeToString(fileContent);
			byteArrayOutputStream.close();
		} catch (IOException e) {
			throw e;
		} finally {
			if(null != byteArrayOutputStream) {
				try{
					byteArrayOutputStream.close();
				} catch(IOException exception) {
					throw exception;
				}
			}
		}
		return result;
	}
	
	public static int device(HttpServletRequest request) {
		String header = request.getHeader("User-Agent").toLowerCase().replaceAll(" ", "");
		// unknown(-1), android(1), iOS(2)
		return (header.indexOf("mobile") > -1)
			? (header.indexOf("android") > -1)
				? 1 : 2//"android" : "iOS"
			: -1
		;		
	}

	public static int app(Map<String, Object> datas) {
		String provider = (String)datas.get("provider");
		// 설정파일에 들어가면 좋겟는데...
		return ("001".equals(provider)
			|| "100".equals(provider))
			? 1
			: "101".equals(provider)
				? 2
				: -1
		;
	}

	public static String deeplink(int devCls, String m200Base64, String callback) {
		String result = "";
		switch(devCls) {
		// "android"
		case 1:
			result = "mobileid://verify?data_type=byte&data=" + m200Base64 + "&clientScheme=" + (org.apache.commons.lang3.StringUtils.isEmpty(callback) ? "" : callback);
		// "iOS"
		case 2:
			result = "MobileID://verify?data_type=byte&mode=direct&data=" + m200Base64 + "&clientScheme=" + (org.apache.commons.lang3.StringUtils.isEmpty(callback) ? "" : callback);
		default:
			break;
		}
		
		return result;
	}
	
	public static boolean isEmpty(String str) {
		return (str == null || "".equals(str));
	}
	
	public static Properties loadUcpidProps(InputStream inputStream) {
		Properties props = new Properties();
		//FileInputStream fileInputStream = null;
		try{
			//fileInputStream = new FileInputStream(new File(path));
			props.load(inputStream);
		} catch(java.io.FileNotFoundException e){
			System.err.println("FileNotFoundException error");
		} catch(java.lang.NullPointerException e){System.err.println("NullPointerException error");}catch(Exception e){
			System.err.println("props Not Found");
		}
		return	props;
	}
}
