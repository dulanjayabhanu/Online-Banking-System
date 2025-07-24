package lk.jiat.app.web.security;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.credential.Credential;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;
import lk.jiat.app.core.model.entity.User;
import lk.jiat.app.core.service.UserAuthSession;
import lk.jiat.app.core.service.UserSession;

import java.util.Set;

@ApplicationScoped
public class AppIdentityStore implements IdentityStore {

    @EJB
    private UserAuthSession userAuthSession;

    @EJB
    private UserSession userSession;

    @Override
    public CredentialValidationResult validate(Credential credential) {
        if(credential instanceof UsernamePasswordCredential){
            UsernamePasswordCredential upc = (UsernamePasswordCredential) credential;

            if(userAuthSession.validateUser(upc.getCaller(), upc.getPasswordAsString())){
                User user = userSession.getUserByNic(upc.getCaller());

                if(user != null){
                    return new CredentialValidationResult(user.getNic(), Set.of(user.getUserType().name()));
                }
            }
        }

        return CredentialValidationResult.INVALID_RESULT;
    }
}
