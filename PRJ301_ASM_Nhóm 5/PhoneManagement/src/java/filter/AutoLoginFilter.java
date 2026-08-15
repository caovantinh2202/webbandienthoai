package filter;

import dao.AccountDAO;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.Account;
import utils.RememberMeUtil;

public class AutoLoginFilter implements Filter {

    private final AccountDAO accountDAO = new AccountDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        Account account = session == null ? null : (Account) session.getAttribute("account");

        if (account == null) {
            Account rememberedAccount = RememberMeUtil.restoreRememberedAccount(httpRequest, httpResponse, accountDAO);
            if (rememberedAccount != null) {
                httpRequest.getSession(true).setAttribute("account", rememberedAccount);
            }
        }

        chain.doFilter(request, response);
    }
}
