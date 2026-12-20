package com.taskflow.service;

import com.taskflow.dao.MemberDAO;
import com.taskflow.model.Member;
import com.taskflow.model.Session;
import com.taskflow.model.Role;
import com.taskflow.exception.ServiceException;
import com.taskflow.util.PasswordUtil;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Arrays;

public class MemberService {

    private final MemberDAO memberDAO = new MemberDAO();

    public MemberService() {

    }

    private void requireAdmin(Session session)
            throws ServiceException {

        if (session == null || session.getRole() != Role.ADMIN) {
            throw new ServiceException("Access denied. Admin only.");
        }

        if (session.getAdminId() <= 0
                || session.getUserId() != session.getAdminId()) {
            throw new ServiceException("Invalid admin session.");
        }
    }

    public List<Member> listMembers(Session session)
            throws ServiceException {

        requireAdmin(session);

        try {

            return memberDAO.findAllByAdminId(
                    session.getAdminId()
            );

        } catch (SQLException e) {

            throw new ServiceException(
                    "Unable to retrieve members.", e
            );
        }
    }

    private String validateFullName(String fullName)
            throws ServiceException {

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new ServiceException("Full name is required.");
        }

        String name = fullName.trim();

        if (name.length() > 100) {
            throw new ServiceException("Full name is too long.");
        }

        return name;
    }

    private String validateEmail(String email)
            throws ServiceException {

        if (email == null || email.isBlank()) {
            throw new ServiceException("Email is required.");
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        if (normalizedEmail.length() > 150) {
            throw new ServiceException("Email is too long.");
        }

        if (!normalizedEmail.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new ServiceException("Invalid email format.");
        }

        return normalizedEmail;
    }



    public int createMember(Session session, String fullName,
                            String email, char[] password)
            throws ServiceException {

        try {

            requireAdmin(session);

            String name = validateFullName(fullName);
            String normalizedEmail = validateEmail(email);

            if (password == null || password.length < 8) {
                throw new ServiceException(
                        "Password must contain at least 8 characters."
                );
            }

            Member member = new Member(
                    0,
                    session.getAdminId(),
                    name,
                    normalizedEmail
            );

            String passwordHash = PasswordUtil.hash(password);

            return memberDAO.insert(member, passwordHash);

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new ServiceException(
                        "This email is already used.", e
                );
            }

            throw new ServiceException(
                    "Unable to create member.", e
            );

        } catch (IllegalStateException e) {

            throw new ServiceException(
                    "Unable to hash password.", e
            );

        } finally {

            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }


    public void updateMember(Session session, int memberId,
                             String fullName, String email)
            throws ServiceException {

        requireAdmin(session);

        if (memberId <= 0) {
            throw new ServiceException("Invalid member ID.");
        }

        String name = validateFullName(fullName);
        String normalizedEmail = validateEmail(email);

        Member member = new Member(
                memberId,
                session.getAdminId(),
                name,
                normalizedEmail
        );

        try {

            boolean updated = memberDAO.update(member);

            if (!updated) {
                throw new ServiceException(
                        "Member not found or access denied."
                );
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new ServiceException(
                        "This email is already used.", e
                );
            }

            throw new ServiceException(
                    "Unable to update member.", e
            );
        }
    }

    public void deleteMember(Session session, int memberId)
            throws ServiceException {

        requireAdmin(session);

        if (memberId <= 0) {
            throw new ServiceException("Invalid member ID.");
        }

        try {

            boolean deleted = memberDAO.delete(
                    session.getAdminId(),
                    memberId
            );

            if (!deleted) {
                throw new ServiceException(
                        "Member not found or access denied."
                );
            }

        } catch (SQLException e) {

            throw new ServiceException(
                    "Unable to delete member.", e
            );
        }
    }
}