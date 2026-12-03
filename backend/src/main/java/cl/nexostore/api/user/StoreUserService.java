
package cl.nexostore.api.user;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StoreUserService {

    private final StoreUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public StoreUserService(
            StoreUserRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<StoreUser> listar() {
        return repository.findAll();
    }

    public StoreUser obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"));
    }

    public StoreUser crear(StoreUser datos) {
        String email = normalizarEmail(datos.getEmail());

        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya esta registrado");
        }

        StoreUser usuario = new StoreUser();
        usuario.setName(datos.getName());
        usuario.setEmail(email);
        usuario.setPassword(
                passwordEncoder.encode(datos.getPassword()));
        usuario.setRole("CLIENT");
        usuario.setActive(true);

        return repository.save(usuario);
    }

    public StoreUser actualizar(Long id, StoreUser datos) {
        StoreUser actual = obtener(id);

        String email = normalizarEmail(datos.getEmail());

        repository.findByEmailIgnoreCase(email).ifPresent(
                encontrado -> {
                    if (!encontrado.getId().equals(id)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "El correo ya esta registrado");
                    }
                });

        actual.setName(datos.getName());
        actual.setEmail(email);
        actual.setActive(datos.isActive());

        return repository.save(actual);
    }

    public void eliminar(Long id) {
        StoreUser usuario = obtener(id);
        repository.delete(usuario);
    }

    private String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo es obligatorio");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
