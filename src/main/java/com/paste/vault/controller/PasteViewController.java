package com.paste.vault.controller;

import com.paste.vault.entity.Paste;
import com.paste.vault.exception.PasteNotFoundException;
import com.paste.vault.service.PasteService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;

@RestController
@RequestMapping("/p")
@RequiredArgsConstructor
public class PasteViewController {

    private static final String TEST_TIME_HEADER = "x-test-now-ms";

    private final PasteService pasteService;

    @GetMapping(value = "/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> viewPaste(
            @PathVariable String id,
            HttpServletRequest httpRequest) {

        Long testTimeMs = getTestTimeMs(httpRequest);

        try {
            Paste paste = pasteService.getPasteForView(id, testTimeMs);
            String html = buildHtmlPage(paste);
            return ResponseEntity.ok(html);
        } catch (PasteNotFoundException e) {
            String errorHtml = buildErrorPage("Paste not found");
            return ResponseEntity.status(404).body(errorHtml);
        }
    }

    /**
     * Builds HTML page with paste content (XSS safe)
     */
    private String buildHtmlPage(Paste paste) {
        String escapedContent = HtmlUtils.htmlEscape(paste.getContent());

        return """                                                                                                                                                                
                  <!DOCTYPE html>                                                                                                                                                   
                  <html lang="en">                                                                                                                                                  
                  <head>                                                                                                                                                            
                      <meta charset="UTF-8">                                                                                                                                        
                      <meta name="viewport" content="width=device-width, initial-scale=1.0">                                                                                        
                      <title>Paste Vault</title>                                                                                                                                    
                      <style>                                                                                                                                                       
                          body {                                                                                                                                                    
                              font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, sans-serif;                                                       
                              max-width: 800px;                                                                                                                                     
                              margin: 0 auto;                                                                                                                                       
                              padding: 20px;                                                                                                                                        
                              background-color: #f5f5f5;                                                                                                                            
                          }                                                                                                                                                         
                          .container {                                                                                                                                              
                              background-color: white;                                                                                                                              
                              border-radius: 8px;                                                                                                                                   
                              padding: 20px;                                                                                                                                        
                              box-shadow: 0 2px 4px rgba(0,0,0,0.1);                                                                                                                
                          }                                                                                                                                                         
                          h1 {                                                                                                                                                      
                              color: #333;                                                                                                                                          
                              margin-bottom: 20px;                                                                                                                                  
                          }                                                                                                                                                         
                          pre {                                                                                                                                                     
                              background-color: #f8f8f8;                                                                                                                            
                              border: 1px solid #ddd;                                                                                                                               
                              border-radius: 4px;                                                                                                                                   
                              padding: 15px;                                                                                                                                        
                              overflow-x: auto;                                                                                                                                     
                              white-space: pre-wrap;                                                                                                                                
                              word-wrap: break-word;                                                                                                                                
                          }                                                                                                                                                         
                      </style>                                                                                                                                                      
                  </head>                                                                                                                                                           
                  <body>                                                                                                                                                            
                      <div class="container">                                                                                                                                       
                          <h1>Paste Vault</h1>                                                                                                                                      
                          <pre>%s</pre>                                                                                                                                             
                      </div>                                                                                                                                                        
                  </body>                                                                                                                                                           
                  </html>                                                                                                                                                           
                  """.formatted(escapedContent);
    }

    /**
     * Builds error HTML page
     */
    private String buildErrorPage(String message) {
        String escapedMessage = HtmlUtils.htmlEscape(message);

        return """                                                                                                                                                                
                  <!DOCTYPE html>                                                                                                                                                   
                  <html lang="en">                                                                                                                                                  
                  <head>                                                                                                                                                            
                      <meta charset="UTF-8">                                                                                                                                        
                      <meta name="viewport" content="width=device-width, initial-scale=1.0">                                                                                        
                      <title>Error - Paste Vault</title>                                                                                                                            
                      <style>                                                                                                                                                       
                          body {                                                                                                                                                    
                              font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, sans-serif;                                                       
                              max-width: 800px;                                                                                                                                     
                              margin: 0 auto;                                                                                                                                       
                              padding: 20px;                                                                                                                                        
                              background-color: #f5f5f5;                                                                                                                            
                          }                                                                                                                                                         
                          .container {                                                                                                                                              
                              background-color: white;                                                                                                                              
                              border-radius: 8px;                                                                                                                                   
                              padding: 20px;                                                                                                                                        
                              box-shadow: 0 2px 4px rgba(0,0,0,0.1);                                                                                                                
                              text-align: center;                                                                                                                                   
                          }                                                                                                                                                         
                          h1 {                                                                                                                                                      
                              color: #e74c3c;                                                                                                                                       
                          }                                                                                                                                                         
                          p {                                                                                                                                                       
                              color: #666;                                                                                                                                          
                          }                                                                                                                                                         
                      </style>                                                                                                                                                      
                  </head>                                                                                                                                                           
                  <body>                                                                                                                                                            
                      <div class="container">                                                                                                                                       
                          <h1>404</h1>                                                                                                                                              
                          <p>%s</p>                                                                                                                                                 
                      </div>                                                                                                                                                        
                  </body>                                                                                                                                                           
                  </html>                                                                                                                                                           
                  """.formatted(escapedMessage);
    }

    /**
     * Extracts test time from header if present
     */
    private Long getTestTimeMs(HttpServletRequest request) {
        String header = request.getHeader(TEST_TIME_HEADER);
        if (header == null || header.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(header);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
