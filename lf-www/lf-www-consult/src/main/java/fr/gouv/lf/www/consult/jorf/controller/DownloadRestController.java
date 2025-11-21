package fr.gouv.lf.www.consult.jorf.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping(value = "/download")
public interface DownloadRestController {

  @RequestMapping(value = "/url", method = RequestMethod.GET)
  @ResponseBody
  public String displayLink(@RequestParam(name = "id") String id,
                            @RequestParam(name = "captcha", required=false) String captcha,
                            @RequestParam(name = "pagePdf", required=false) String pagePdf,
                            HttpServletRequest request, HttpServletResponse response);

  @RequestMapping(value = "/file/{fileHash}/{fileOrigin}", method = RequestMethod.GET)
  public void displayFile(@PathVariable(value = "fileHash") String fileHash,
        @PathVariable(value = "fileOrigin") String fileOrigin, HttpServletResponse response);

  @RequestMapping(value = "/file/pdf/{fileName}/{fileOrigin}", method = RequestMethod.GET)
  public void displayPDFFile(@PathVariable(value = "fileName") String fileName,
        @PathVariable(value = "fileOrigin") String fileOrigin, HttpServletResponse response);

  @RequestMapping(value = "/secure/file/{token}", method = RequestMethod.GET)
  public void displaySecureFile(@PathVariable(value = "token") String token,
        HttpServletResponse response, HttpServletRequest request, HttpSession session);

}
