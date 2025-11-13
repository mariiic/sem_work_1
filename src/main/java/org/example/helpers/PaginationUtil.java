package org.example.helpers;

public class PaginationUtil {
    public final static int PROVIDERS_PER_PAGE = 5;

   public int getPage(String pageParam){
       int page = 1;
       if (pageParam != null) {
           page = Integer.valueOf(pageParam);
       }
       return page;
   }

    public int countOffset(int page){
        int offset = (page-1) * PROVIDERS_PER_PAGE;
        return offset;
    }

    public boolean isLastPage(int page, int totalQuantity){
        return (page * PROVIDERS_PER_PAGE) >= totalQuantity;
    }

    public String getOrder(String orderParam){
        String order = "DESC";
        if (orderParam != null && !orderParam.isEmpty()) {
            order = orderParam.toUpperCase();
        }
        return order;
    }
}
