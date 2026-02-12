package hi.onetest.security;

import hi.onetest.db.TableRepository;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import static lombok.AccessLevel.PACKAGE;
import static lombok.AccessLevel.PRIVATE;

@Service
@AllArgsConstructor(access = PACKAGE)
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class UserDetailsServiceImpl implements UserDetailsService {
    TableRepository tableRepository;

    @Override
    public UserDetails loadUserByUsername(String apiKey) throws UsernameNotFoundException {
        try {
            val user = tableRepository.select("select name, password, 'ROLE_USER' from users where api_key = ?", apiKey).get(1);
            return User.builder().username(user[0])
                    .password(user[1])
                    .authorities(user[2])
                    .build();
        } catch (Exception e) {
            throw new UsernameNotFoundException(apiKey);
        }
    }
}
