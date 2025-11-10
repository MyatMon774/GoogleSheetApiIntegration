package com.googleapi.googlesheetapi.util;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.Permission;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.Sheet;
import com.google.api.services.sheets.v4.model.SheetProperties;
import com.google.api.services.sheets.v4.model.Spreadsheet;
import com.google.api.services.sheets.v4.model.SpreadsheetProperties;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.googleapi.googlesheetapi.dto.GoogleSheetDTO;
import com.googleapi.googlesheetapi.dto.GoogleSheetResponseDTO;

@Component
public class GoogleApiUtil {
	
	


	  private static final String APPLICATION_NAME = "Google Sheets API Java Quickstart";
	  private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
	  private static final String TOKENS_DIRECTORY_PATH = "tokens.path";

	  /**
	   * Global instance of the scopes required by this quickstart.
	   * If modifying these scopes, delete your previously saved tokens/ folder.
	   */
	  private static final List<String> SCOPES =
	      Arrays.asList(SheetsScopes.SPREADSHEETS,SheetsScopes.DRIVE);
	  private static final String CREDENTIALS_FILE_PATH = "/credentials.json";

	  /**
	   * Creates an authorized Credential object.
	   *
	   * @param HTTP_TRANSPORT The network HTTP Transport.
	   * @return An authorized Credential object.
	   * @throws IOException If the credentials.json file cannot be found.
	   */
	  private static Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT)
	      throws IOException {
	    // Load client secrets.
	    InputStream in = GoogleApiUtil.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
	    if (in == null) {
	      throw new FileNotFoundException("Resource not found: " + CREDENTIALS_FILE_PATH);
	    }
	    GoogleClientSecrets clientSecrets =
	        GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

	    // Build flow and trigger user authorization request.
	    GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
	        HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
	        .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(System.getProperty("user.home"),TOKENS_DIRECTORY_PATH)))
	        .setAccessType("offline")
	        .build();
	    LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
	    return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
	  }
	  
	  public Map<Object,Object> getDataFromSheet() throws GeneralSecurityException, IOException {
		  
		    final String spreadsheetId = "1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms";
		    final String range = "Class Data!A2:E";
		    Sheets service = getSheetService();
		    ValueRange response = service.spreadsheets().values()
		        .get(spreadsheetId, range)
		        .execute();
		    List<List<Object>> values = response.getValues();
		    Map<Object,Object> data = new HashMap<>();
		    if (values == null || values.isEmpty()) {
		      System.out.println("No data found.");
		    } else {
		      System.out.println("Name, Major");
		      for (List row : values) {
		        // Print columns A and E, which correspond to indices 0 and 4.
		    	data.put( row.get(0), row.get(4));
		       // System.out.printf("%s, %s\n", row.get(0), row.get(4));
		      }
		    }
		    return data;
	  }

	  private Sheets getSheetService() throws GeneralSecurityException, IOException {
		final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
		Sheets service =
		    new Sheets.Builder(HTTP_TRANSPORT, JSON_FACTORY, getCredentials(HTTP_TRANSPORT))
		        .setApplicationName(APPLICATION_NAME)
		        .build();
		return service;
	  }
	  private Drive getDriveService() throws GeneralSecurityException, IOException {
			final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
			Drive driveService =
			    new Drive.Builder(HTTP_TRANSPORT, JSON_FACTORY, getCredentials(HTTP_TRANSPORT))
			        .setApplicationName(APPLICATION_NAME)
			        .build();
			return driveService;
	  }
	  public GoogleSheetResponseDTO createSheet(GoogleSheetDTO request) throws GeneralSecurityException, IOException {
		// TODO Auto-generated method stub
		Sheets service = getSheetService();
		
		SpreadsheetProperties spreadSheetProperties = new SpreadsheetProperties();
		spreadSheetProperties.setTitle(request.getSheetName());
		SheetProperties sheetProperties = new SheetProperties();
		sheetProperties.setTitle(request.getSheetName());
		Sheet sheet = new Sheet().setProperties(sheetProperties);
		Spreadsheet spreadsheet = new Spreadsheet().setProperties(spreadSheetProperties).setSheets(Collections.singletonList(sheet));
		Spreadsheet createdResponse = service.spreadsheets().create(spreadsheet).execute();
		ValueRange valueRange = new ValueRange().setValues(request.getDataToBeUpdated());
		service.spreadsheets().values().update(createdResponse.getSpreadsheetId(), "A1", valueRange).setValueInputOption("RAW").execute();
		
		GoogleSheetResponseDTO response = new GoogleSheetResponseDTO();
		response.setSpreadSheetId(createdResponse.getSpreadsheetId());
		response.setSpreadSheetUrl(createdResponse.getSpreadsheetUrl());
		if(!request.getEmails().isEmpty()) {
			Drive driveService = getDriveService();
			request.getEmails().forEach(emailAddress->{
				Permission permission = new Permission().setType("user").setRole("writer").setEmailAddress(emailAddress);
				try {
					driveService.permissions().create(createdResponse.getSpreadsheetId(), permission).setSendNotificationEmail(true).setEmailMessage("Beginner Google Sheet Permission Testing").execute();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			});
		}
		
		return response;
		//return service.spreadsheets().create(spreadsheet).execute().getSpreadsheetUrl();
		
	  }
	  


}