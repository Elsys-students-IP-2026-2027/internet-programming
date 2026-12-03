package org.example.servlet;


import jakarta.servlet.MultipartConfigElement;
import org.apache.catalina.Context;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;


public class Main {
    private static final Logger log = LogManager.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        log.info("Starting Tomcat...");

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8083);
        tomcat.setBaseDir("temp");
        Connector connector = new Connector();
        connector.setPort(8083);
        tomcat.setConnector(connector);

        Context context = tomcat.addContext("", null);

        MyFilter myFilter = new MyFilter();

        FilterDef filterDef = new FilterDef();
        filterDef.setFilterName("myFilter");
        filterDef.setFilterClass(myFilter.getClass().getName());
        context.addFilterDef(filterDef);

        FilterMap filterMap = new FilterMap();
        filterMap.setFilterName("myFilter");
        filterMap.addURLPattern("/*");
        context.addFilterMap(filterMap);

        log.info("Registering UserServlet");
        Tomcat.addServlet(context, "userServlet", new UserServlet());
        context.addServletMappingDecoded("/UserServlet", "userServlet");

        log.info("Registering MultipartServlet");
        MultipartConfigElement multipartConfig = new MultipartConfigElement(
                "",
                20_000_000,
                40_000_000,
                0
        );
        Tomcat.addServlet(context, "upload", new MultipartServlet())
                .setMultipartConfigElement(multipartConfig);
        context.addServletMappingDecoded("/upload", "upload");

        tomcat.start();
        log.info("Tomcat started");
        tomcat.getServer().await();
    }
}
