package com.unimelb.swen90007.domain.accounts;
import com.unimelb.swen90007.data_source.UserRepository;
import com.unimelb.swen90007.domain.wallets.Wallet;
import com.unimelb.swen90007.domain.wallets.WalletService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class UserAccountService implements UserDetailsService {
        private UserRepository userRepository;
        private WalletService walletService;

        public void setUserRepository(UserRepository userRepository){
            if (this.userRepository == null){
                this.userRepository = userRepository;
            } else {
                throw new UsernameNotFoundException("Repo already set");
            }
        }


        public UserAccountService(UserRepository userRepository, WalletService walletService) {
            this.userRepository = userRepository;
            this.walletService = walletService;
        }

        @Override
        public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
                System.out.println("Query executing");
            UserDetails user = this.userRepository.findByEmail(username);
            if (user == null) {
                throw new UsernameNotFoundException(username);
            }
            return user;
        }

        public void RegisterUser(String firstName, String lastName,
                                 String userEmail, String password, String roleType){
                if (this.userRepository.findByEmail(userEmail) != null){
                    throw new RuntimeException("Email already exists");
                }
                User user = null;
                if (roleType.equals("rider")) {
                    user = new Rider(firstName, lastName, userEmail, password);
                } else if (roleType.equals("driver")) {
                    user = new Driver(firstName, lastName, userEmail, password);
                } else {
                    throw new RuntimeException("No such type of role " + roleType);
                }
                this.userRepository.insert(user);
                this.walletService.createWallet(userEmail);
        }
}
