package za.ac.cput.service;

import za.ac.cput.domain.User;

import java.util.List;

public interface IUserService extends IService<User, String> {

    User create(User user);

    User update(String userId, User user);

    List<User> getAll();
}
