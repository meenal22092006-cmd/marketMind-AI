package com.aimarketing;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/api/*")
public class MarketingServlet extends HttpServlet {
    private final List<Map<String,Object>> campaigns = new ArrayList<>();

    @Override
    public void init() {
        campaigns.add(campaign(1,"Summer Sale Campaign","Instagram", "Active",12500,840));
        campaigns.add(campaign(2,"New Product Launch","Facebook", "Active",8900,520));
        campaigns.add(campaign(3,"Brand Awareness","Google Ads", "Paused",6400,310));
    }

    private Map<String,Object> campaign(int id,String name,String platform,
       String status,int reach,int clicks) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("id",id); m.put("name",name); m.put("platform",platform);
        m.put("status",status); m.put("reach",reach); m.put("clicks",clicks);
        return m;
    }

    private void json(HttpServletResponse res,Object data) throws IOException {
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write(new com.google.gson.Gson().toJson(data));
    }

    @Override
    protected void doGet(HttpServletRequest req,HttpServletResponse res)
        throws IOException {
        String path=req.getPathInfo();
        if ("/dashboard".equals(path)) {
            Map<String,Object> d=new LinkedHashMap<>();
            d.put("campaigns",campaigns.size());
            d.put("reach",27800);
            d.put("clicks",1670);
            d.put("conversions",246);
            d.put("campaignList",campaigns);
            json(res,d);
        } else if ("/campaigns".equals(path)) {
            json(res,campaigns);
        } else {
            res.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,HttpServletResponse res)
        throws IOException {
        String path=req.getPathInfo();
        if ("/ai/generate".equals(path)) {
            Map<?,?> body=new com.google.gson.Gson().fromJson(
                req.getReader(),Map.class);
            String topic=String.valueOf(body.containsKey("topic") ? body.get("topic") : "our product");
            String platform=String.valueOf(body.containsKey("platform") ? body.get("platform") : "Instagram");
            Map<String,String> result=new LinkedHashMap<>();
            result.put("content","✨ Discover something amazing with "+topic+
                "! Upgrade your experience today. Don't miss out — explore now! #Marketing #"+ 
                topic.replaceAll("[^A-Za-z0-9]",""));
            result.put("platform",platform);
            result.put("mode","Demo AI generator");
            json(res,result);
        } else if ("/campaigns".equals(path)) {
            Map<?,?> body=new com.google.gson.Gson().fromJson(
                req.getReader(),Map.class);
            int id=campaigns.size()+1;
            campaigns.add(campaign(id,
                String.valueOf(body.get("name")),
                String.valueOf(body.get("platform")),
                "Active",0,0));
            json(res,Map.of("success",true,"message","Campaign created"));
        } else {
            res.sendError(404);
        }
    }
}
