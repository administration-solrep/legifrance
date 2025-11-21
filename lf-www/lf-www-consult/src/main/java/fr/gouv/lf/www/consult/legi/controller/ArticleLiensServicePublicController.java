package fr.gouv.lf.www.consult.legi.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;

@RestController
@RequestMapping(value = "/articleLiensServicePublic")
public interface ArticleLiensServicePublicController {

    public String getArticleLiensServicePublic(HttpServletRequest request, HttpServletResponse response)throws ParseException;

}
