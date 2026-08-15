package controller;

import dao.AdminAccountDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.Account;
import utils.PasswordUtil;

@WebServlet(name = "AdminAccountServlet", urlPatterns = {
    "/admin/customers", "/admin/customers/detail", "/admin/employees", "/admin/employees/new", "/admin/employees/edit", "/admin/employees/save",
    "/admin/accounts/lock", "/admin/accounts/unlock", "/admin/accounts/delete", "/admin/activity-logs"
})
public class AdminAccountServlet extends AdminServletSupport {

    private final AdminAccountDAO accountDAO = new AdminAccountDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        switch (request.getServletPath()) {
            case "/admin/customers":
                if (!requireRoles(request, response, "Admin")) {
                    return;
                }
                showCustomers(request, response);
                break;
            case "/admin/customers/detail":
                if (!requireRoles(request, response, "Admin")) {
                    return;
                }
                showCustomerDetail(request, response);
                break;
            case "/admin/employees":
                if (!requireRoles(request, response, "Admin")) {
                    return;
                }
                showEmployees(request, response);
                break;
            case "/admin/employees/new":
            case "/admin/employees/edit":
                if (!requireRoles(request, response, "Admin")) {
                    return;
                }
                showEmployeeForm(request, response);
                break;
            case "/admin/activity-logs":
                if (!requireRoles(request, response, "Admin")) {
                    return;
                }
                showActivityLogs(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/customers");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Account actor = currentAccount(request);
        int accountID = parseInt(request.getParameter("id"), 0);
        switch (request.getServletPath()) {
            case "/admin/employees/save":
                if (!requireRoles(request, response, "Admin")) {
                    return;
                }
                try {
                    saveEmployee(request, actor);
                    flashSuccess(request, "Đã lưu nhân viên.");
                    response.sendRedirect(request.getContextPath() + "/admin/employees");
                } catch (AdminValidationException ex) {
                    flashErrors(request, ex.getErrors());
                    response.sendRedirect(redirectBack(request, "/admin/employees/new"));
                } catch (RuntimeException ex) {
                    flashError(request, friendlyDataError(ex, "Không lưu được tài khoản nhân viên."));
                    response.sendRedirect(redirectBack(request, "/admin/employees"));
                }
                break;
            case "/admin/accounts/lock":
                if (!requireRoles(request, response, "Admin")) {
                    return;
                }
                if (accountID != actor.getAccountID() && canManageAccount(actor, accountID)) {
                    accountDAO.lockAccount(accountID, param(request, "reason"), actor.getAccountID());
                }
                response.sendRedirect(redirectBack(request, "/admin/customers"));
                break;
            case "/admin/accounts/unlock":
                if (!requireRoles(request, response, "Admin")) {
                    return;
                }
                if (canManageAccount(actor, accountID)) {
                    accountDAO.unlockAccount(accountID, actor.getAccountID());
                }
                response.sendRedirect(redirectBack(request, "/admin/customers"));
                break;
            case "/admin/accounts/delete":
                if (!requireRoles(request, response, "Admin")) {
                    return;
                }
                if (accountID != actor.getAccountID() && canManageAccount(actor, accountID)) {
                    accountDAO.softDeleteAccount(accountID, actor.getAccountID());
                }
                response.sendRedirect(redirectBack(request, "/admin/customers"));
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/customers");
                break;
        }
    }

    private void showCustomers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/customers");
        request.setAttribute("summaryCards", accountDAO.customerSummaryCards());
        request.setAttribute("pageData", accountDAO.listCustomers(param(request, "keyword"), param(request, "status"),
                param(request, "sort"), param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/account/customers.jsp").forward(request, response);
    }

    private void showCustomerDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int accountID = parseInt(request.getParameter("id"), 0);
        Map<String, Object> customer = accountDAO.findCustomerDetail(accountID);
        if (customer.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/customers");
            return;
        }
        request.setAttribute("customer", customer);
        request.setAttribute("customerStats", accountDAO.customerDetailStats(accountID));
        request.setAttribute("customerAddresses", accountDAO.findCustomerAddresses(accountID));
        setListMeta(request, "/admin/customers/detail");
        request.setAttribute("pageData", accountDAO.findCustomerOrdersPage(accountID, parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/account/customer-detail.jsp").forward(request, response);
    }

    private void showEmployees(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/employees");
        request.setAttribute("summaryCards", accountDAO.employeeSummaryCards());
        request.setAttribute("pageData", accountDAO.listEmployees(param(request, "keyword"), param(request, "roleName"),
                param(request, "status"), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.setAttribute("roleOptions", accountDAO.employeeRoleOptions());
        request.getRequestDispatcher("/jsp/admin/account/employees.jsp").forward(request, response);
    }

    private void showEmployeeForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("roleOptions", accountDAO.employeeRoleOptions());
        Map<String, Object> employee = accountDAO.findEmployee(parseInt(request.getParameter("id"), 0));
        if (!employee.isEmpty()) {
            request.setAttribute("employee", employee);
        }
        request.getRequestDispatcher("/jsp/admin/account/employee-form.jsp").forward(request, response);
    }

    private void showActivityLogs(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/activity-logs");
        request.setAttribute("summaryCards", accountDAO.activityLogSummaryCards());
        request.setAttribute("pageData", accountDAO.listActivityLogs(param(request, "keyword"),
                param(request, "sort"), param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/account/activity-logs.jsp").forward(request, response);
    }

    private void saveEmployee(HttpServletRequest request, Account actor) {
        int accountID = parseInt(request.getParameter("id"), 0);
        int roleID = parseInt(request.getParameter("roleID"), 0);
        String email = param(request, "email");
        String fullName = param(request, "fullName");
        String phone = param(request, "phone");
        String employeeCode = param(request, "employeeCode");
        String department = param(request, "department");
        String position = param(request, "position");
        String hiredAt = param(request, "hiredAt");
        String password = param(request, "password");

        List<String> errors = new ArrayList<>();
        validateRequired(errors, fullName, "Họ tên");
        validateMaxLength(errors, fullName, 100, "Họ tên");
        validateRequired(errors, email, "Email");
        validateMaxLength(errors, email, 255, "Email");
        validateEmail(errors, email, "Email");
        validatePhone(errors, phone, "Số điện thoại");
        validateMaxLength(errors, phone, 20, "Số điện thoại");
        validatePositiveId(errors, roleID, "vai trò");
        validateRequired(errors, employeeCode, "Mã nhân viên");
        validateMaxLength(errors, employeeCode, 50, "Mã nhân viên");
        validateMaxLength(errors, department, 100, "Bộ phận");
        validateMaxLength(errors, position, 100, "Chức vụ");
        validateDate(errors, hiredAt, "Ngày vào làm");
        if (accountID <= 0) {
            validateRequired(errors, password, "Mật khẩu");
        }
        if (!password.isEmpty() && password.length() < 6) {
            errors.add("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        if (roleID > 0 && !accountDAO.employeeRoleExists(roleID)) {
            errors.add("Vai trò nhân viên không hợp lệ.");
        }
        if (!email.isEmpty() && accountDAO.emailExistsForOther(email, accountID)) {
            errors.add("Email đã tồn tại trong hệ thống.");
        }
        if (!employeeCode.isEmpty() && accountDAO.employeeCodeExistsForOther(employeeCode, accountID)) {
            errors.add("Mã nhân viên đã tồn tại trong hệ thống.");
        }
        validateOrThrow(errors);

        String passwordHash = password.isEmpty() ? "" : PasswordUtil.sha256(password);
        accountDAO.saveEmployee(accountID, roleID, email, passwordHash, fullName, phone, employeeCode,
                department, position, hiredAt,
                checkbox(request, "active"), actor.getAccountID());
    }

    private boolean canManageAccount(Account actor, int targetAccountID) {
        if (actor == null || targetAccountID <= 0 || actor.getAccountID() == targetAccountID) {
            return false;
        }
        String targetRole = accountDAO.findAccountRoleName(targetAccountID);
        if (hasAnyRole(actor, "Admin")) {
            return !targetRole.isEmpty();
        }
        return false;
    }
}
