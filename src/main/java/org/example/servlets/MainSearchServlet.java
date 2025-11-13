package org.example.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.helpers.PaginationUtil;
import org.example.helpers.dto.ProviderDTO;
import org.example.models.ServiceType;
import org.example.services.interfaces.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/service-search")
public class MainSearchServlet extends HttpServlet {
    private UserCatalogService userCatalogService;
    private ServiceTypeService serviceTypeService;
    private PaginationUtil paginationUtil;
    private RatingService ratingService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.userCatalogService = (UserCatalogService) config.getServletContext().getAttribute("userCatalogService");
        this.serviceTypeService = (ServiceTypeService) config.getServletContext().getAttribute("serviceTypeService");
        this.ratingService = (RatingService) config.getServletContext().getAttribute("ratingService");
        this.paginationUtil = new PaginationUtil();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ServiceType> serviceTypes = serviceTypeService.getAllServiceTypes();
        String serviceType = req.getParameter("serviceTypeId");
        Long serviceTypeId = (serviceType == null || serviceType.isEmpty() ? null : Long.valueOf(serviceType));
        String order = paginationUtil.getOrder(req.getParameter("order"));
        int page = paginationUtil.getPage(req.getParameter("page"));
        List<ProviderDTO> providers;
        if (serviceTypeId == null){
            providers = userCatalogService.getAllProvidersInOrder(order, page);
        } else {
            providers = userCatalogService.getAllProvidersByServiceTypeInOrder(serviceTypeId, order, page);
        }
        Map<Long, Double> providersRatings = ratingService.getProvidersAverageRating(providers);
        List<ProviderDTO> providersWithRatings = providers.stream()
                .map(p -> new ProviderDTO(
                        p.getUserId(), p.getServiceTypeId(), p.getDescription(),
                        p.getMinPrice(), p.getMaxPrice(), p.getLogin(),
                        p.getTelegram(), p.getPhoneNumber(),
                        providersRatings.get(p.getUserId())
                ))
                .collect(Collectors.toList());
        boolean isLastPage = paginationUtil.isLastPage(page, providers.size());
        req.setAttribute("serviceTypes", serviceTypes);
        req.setAttribute("providers", providersWithRatings);
        req.setAttribute("page", page);
        req.setAttribute("order", order);
        req.setAttribute("isLastPage", isLastPage);
        req.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(req, resp);
    }
}
