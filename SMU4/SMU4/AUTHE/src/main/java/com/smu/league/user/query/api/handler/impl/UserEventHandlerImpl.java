package com.smu.league.user.query.api.handler.impl;

import com.smu.league.feign.common.LOGCREATED;
import com.smu.league.feign.common.OPERATION_NAMES;
import com.smu.league.feign.common.STATUS;
import com.smu.league.feign.core.payload.FeignPayload;
import com.smu.league.feign.cmd.CreateOperationCommand;
import com.smu.league.feign.exception.ExceptionResponse;
import com.smu.league.feign.query.query.GetByCodeQuery;
import com.smu.league.role.core.model.Role;
import com.smu.league.role.core.payload.RolePayload;
import com.smu.league.role.query.api.repository.RoleRepository;
import com.smu.league.user.cmd.api.command.*;
import com.smu.league.user.core.model.User;
import com.smu.league.user.core.payload.UserPayload;
import com.smu.league.user.query.api.handler.UserEventHandler;
import com.smu.league.user.query.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.springframework.core.io.buffer.DataBufferUtils;
import reactor.core.scheduler.Schedulers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserEventHandlerImpl implements UserEventHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserEventHandlerImpl.class);
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserPayload userPayload;
    private final RolePayload rolePayload;
    private final PasswordEncoder passwordEncoder;
    private final R2dbcEntityTemplate template;
    private final FeignPayload feignPayload;
    @Value("${file.storage.base-path:/mnt/uploads}")
    private String baseStoragePath;
    @Value("${file.storage.photos-path:photos}")
    private String photosPath;
    @Value("${file.storage.docs-path:docs}")
    private String docsPath;
    private Path rootImage;
    private Path rootDocs;

    @Override
    public Mono<User> createSuperAdmin(SuperUserItCreatedCommand command) {
        return Mono.zip(userPayload.getCode(), rolePayload.getCode()).flatMap(tuple -> {
            String code = tuple.getT1();
            String codeR = tuple.getT2();
            User user = User.builder().userId(UUID.randomUUID().toString()).userCode(code).fullname(command.userFullName())
                    .countryCode(command.countryCode())
                    .countryName(command.countryName())
                    .province(command.province())
                    .commune(command.commune())
                    .zone(command.zone())
                    .quarter(command.quarter())
                    .phoneNo(command.mobileNo()).roleCode(codeR).roleName("SUPER_ADMIN_IT")
                    .username(command.username()).password(passwordEncoder.encode(command.password()))
                    .status(STATUS.ENABLE.getCode()).logCreatedAt(LOGCREATED.AT())
                    .logCreatedYear(LOGCREATED.YEAR()).logCreatedMonth(LOGCREATED.MONTH())
                    .logCreatedDate(LOGCREATED.DATE()).email("")
                    .pharmaName("").pharmaCode("").build();

            Role role = Role.builder().roleId(UUID.randomUUID().toString()).roleCode(codeR).roleName("SUPER_ADMIN_IT").permissions("ALL:ADMIN").build();
            return template.insert(user).then(template.insert(role)).thenReturn(user);
        });
    }



    @Override
    public Mono<User> update(UserUpdatedCommand command) {
        return userRepository.findByUserCode(command.userCode()).flatMap(user -> {
            String oldValue = user.getFullname() + ", " + user.getUsername();
            user.setFullname(command.userFullName());
            user.setPhoneNo(command.mobileNo());
            user.setEmail(command.email());
            user.setUsername(command.username());
            user.setCountryCode(command.countryCode());
            user.setCountryName(command.countryName());
            return userRepository.save(user)
                    .flatMap(savedUser -> {
                        String newValue = savedUser.getFullname() + ", " + savedUser.getUsername();
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.UPDATE_USER.getCode(),
                                oldValue,
                                newValue,
                                LOGCREATED.DATE(),
                                savedUser.getPharmaCode(),
                                savedUser.getPharmaName(),
                                savedUser.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                    });
        });
    }





    @Override
    public Mono<User> updateImage(UserImageUpdatedCommand command) {
        return userRepository.findByUserCode(command.userCode())
                .flatMap(user -> {
                    String oldImage = user.getImage();
                    if (command.image() != null) {
                        FilePart filePart = command.image();
                        String originalFilename = filePart.filename();
                        String contentType = filePart.headers().getContentType() != null
                                ? filePart.headers().getContentType().toString()
                                : null;

                        if (!isValidImageType(contentType)) {
                            return Mono.error(new ExceptionResponse(
                                    "Invalid image type. Supported formats: JPEG, PNG, GIF, WebP, BMP, SVG"));
                        }

                        if (rootImage == null) {
                            if (baseStoragePath == null || photosPath == null || docsPath == null) {
                                log.error("Storage configuration missing: baseStoragePath/photosPath/docsPath");
                                return Mono.error(new ExceptionResponse("Storage system not properly initialized"));
                            }
                            rootImage = Path.of(baseStoragePath, photosPath).normalize().toAbsolutePath();
                            rootDocs = Path.of(baseStoragePath, docsPath).normalize().toAbsolutePath();
                            log.info("Storage paths initialized: rootImage={}, rootDocs={}", rootImage, rootDocs);
                        }

                        String fileExtension = getFileExtension(originalFilename, contentType);
                        String cleanPhotoName = sanitizeFilename(user.getUsername());

                        String photoFileName = String.format(
                                "PHOTO_%s_%s_%d%s",
                                LOGCREATED.DATE().replaceAll("[\\s:]", "-"),
                                cleanPhotoName,
                                System.currentTimeMillis(),
                                fileExtension);

                        final Path destinationPhoto = rootImage.resolve(photoFileName).normalize().toAbsolutePath();
                        log.info("Saving photo to: {}", destinationPhoto);

                        Mono<Void> saveFile = Mono.fromRunnable(() -> {
                                    try {
                                        if (!Files.exists(rootImage)) {
                                            Files.createDirectories(rootImage);
                                            log.info("Created directory: {}", rootImage);
                                        }
                                    } catch (IOException e) {
                                        throw new RuntimeException("Cannot create storage directory: " + e.getMessage(), e);
                                    }
                                })
                                .subscribeOn(Schedulers.boundedElastic())
                                .then(DataBufferUtils.write(filePart.content(), destinationPhoto))
                                .doOnSuccess(v -> log.info("Photo saved: {}", destinationPhoto))
                                .doOnError(e -> log.error("Failed to save photo: {}", e.getMessage(), e))
                                .then();

                        return saveFile.then(Mono.defer(() -> {
                            user.setImage(destinationPhoto.toString());
                            return userRepository.save(user);
                        })).flatMap(savedUser -> {
                            CreateOperationCommand operationCommand = new CreateOperationCommand(
                                    OPERATION_NAMES.UPDATE_USER_IMAGE.getCode(),
                                    oldImage,
                                    savedUser.getImage(),
                                    LOGCREATED.DATE(),
                                    savedUser.getPharmaCode(),
                                    savedUser.getPharmaName(),
                                    savedUser.getUsername()
                            );
                            return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                        });
                    }
                    return userRepository.save(user);
                });
    }


    @Override
    public Mono<User> enable(UserChangeStatusCommand command) {
        return userRepository.findByUserCode(command.userCode()).flatMap(user -> {
            user.setStatus(STATUS.ENABLE.getCode());
            return userRepository.save(user)
                    .flatMap(savedUser -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.ENABLE_USER.getCode(),
                                "DISABLE",
                                "ENABLE",
                                LOGCREATED.DATE(),
                                savedUser.getPharmaCode(),
                                savedUser.getPharmaName(),
                                savedUser.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                    });
        });
    }

    @Override
    public Mono<User> disable(UserChangeStatusCommand command) {
        return userRepository.findByUserCode(command.userCode()).flatMap(user -> {
            user.setStatus(STATUS.DISABLE.getCode());
            return userRepository.save(user)
                    .flatMap(savedUser -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.DISABLE_USER.getCode(),
                                "ENABLE",
                                "DISABLE",
                                LOGCREATED.DATE(),
                                savedUser.getPharmaCode(),
                                savedUser.getPharmaName(),
                                savedUser.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                    });
        });
    }


    @Override
    public Mono<User> disableGeo(UserChangeStatusCommand command) {
        return userRepository.findByUserCode(command.userCode()).flatMap(user -> {
            user.setStatusGeo(STATUS.DISABLE.getCode());
            return userRepository.save(user)
                    .flatMap(savedUser -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.DISABLE_GEO.getCode(),
                                "ENABLE",
                                "DISABLE",
                                LOGCREATED.DATE(),
                                savedUser.getPharmaCode(),
                                savedUser.getPharmaName(),
                                savedUser.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                    });
        });
    }

    @Override
    public Mono<User> changePharma(UserUpdatedPharmaCommand command) {
        return userRepository.findByUserCode(command.userCode())
                .flatMap(user -> {
                    String oldPharmaCode = user.getPharmaCode();
                    return feignPayload.retreivePharmaData(new GetByCodeQuery(command.pharmaCode()))
                            .flatMap(lookupPharmacyResponse -> {
                                if (lookupPharmacyResponse.success() && lookupPharmacyResponse.pharmacyResponse() != null) {
                                    user.setPharmaCode(command.pharmaCode());
                                    user.setPharmaName(lookupPharmacyResponse.pharmacyResponse().pharmacyName());
                                    user.setProvince(lookupPharmacyResponse.pharmacyResponse().province());
                                    user.setCommune(lookupPharmacyResponse.pharmacyResponse().commune());
                                    user.setZone(lookupPharmacyResponse.pharmacyResponse().zone());
                                    user.setQuarter(lookupPharmacyResponse.pharmacyResponse().quarter());
                                    user.setLongitude(lookupPharmacyResponse.pharmacyResponse().longitude());
                                    user.setLatitude(lookupPharmacyResponse.pharmacyResponse().latitude());
                                    user.setAddressName(lookupPharmacyResponse.pharmacyResponse().addressName());
                                    user.setRayon(lookupPharmacyResponse.pharmacyResponse().rayon());
                                    user.setStatusGeo(STATUS.ENABLE.getCode());
                                    return userRepository.save(user);
                                }
                                return Mono.just(user);
                            })
                            .flatMap(savedUser -> {
                                if (!savedUser.getPharmaCode().equals(oldPharmaCode)) {
                                    CreateOperationCommand operationCommand = new CreateOperationCommand(
                                            OPERATION_NAMES.CHANGE_PHARMA.getCode(),
                                            oldPharmaCode,
                                            savedUser.getPharmaCode(),
                                            LOGCREATED.DATE(),
                                            savedUser.getPharmaCode(),
                                            savedUser.getPharmaName(),
                                            savedUser.getUsername()
                                    );
                                    return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                                }
                                return Mono.just(savedUser);
                            });
                });
    }

    @Override
    public Mono<User> enableGeo(UserChangeStatusCommand command) {
        return userRepository.findByUserCode(command.userCode()).flatMap(user -> {
            user.setStatusGeo(STATUS.ENABLE.getCode());
            return userRepository.save(user)
                    .flatMap(savedUser -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.ENABLE_GEO.getCode(),
                                "DISABLE",
                                "ENABLE",
                                LOGCREATED.DATE(),
                                savedUser.getPharmaCode(),
                                savedUser.getPharmaName(),
                                savedUser.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                    });
        });
    }


    @Override
    public Mono<User> updatePassword(UpdatePasswordCommand command) {
        return userRepository.findByUserCode(command.userCode()).flatMap(user -> {
            user.setPassword(passwordEncoder.encode(command.newPassword()));
            return userRepository.save(user)
                    .flatMap(savedUser -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.CHANGE_PASSWORD.getCode(),
                                "******",
                                "******",
                                LOGCREATED.DATE(),
                                savedUser.getPharmaCode(),
                                savedUser.getPharmaName(),
                                savedUser.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                    });
        });
    }

    @Override
    public Mono<User> resetPassword(ResetPasswordCommand command) {
        return userRepository.findByUserCode(command.userCode()).flatMap(user -> {
            user.setPassword(passwordEncoder.encode(command.password()));
            return userRepository.save(user)
                    .flatMap(savedUser -> {
                        CreateOperationCommand operationCommand = new CreateOperationCommand(
                                OPERATION_NAMES.RESET_PASSWORD.getCode(),
                                "******",
                                "******",
                                LOGCREATED.DATE(),
                                savedUser.getPharmaCode(),
                                savedUser.getPharmaName(),
                                savedUser.getUsername()
                        );
                        return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                    });
        });
    }


    @Override
    public Mono<Void> resetUserRoles(String code) {
        return userRepository.findByUserCode(code).map(user -> {
            user.setRoleCode("DEFAULT:ROLE");
            return user;
        }).flatMap(users -> userRepository.save(users).then());
    }


    @Override
    public Mono<User> changeRole(UserChangedRoleCommand command) {
        return userRepository.findByUserCode(command.userCode()).flatMap(user -> {
            String oldRoleCode = user.getRoleCode();
            List<String> roleCodes = new ArrayList<>(rolePayload.stringToList(user.getRoleCode()));
            if (roleCodes.contains(command.roleCode())) {
                return Mono.just(user);
            }
            roleCodes.removeIf(role -> role.startsWith(command.roleCode().substring(0, 2)));
            roleCodes.add(command.roleCode());
            return rolePayload.listToString(roleCodes).flatMap(updatedRoles -> {
                user.setRoleCode(updatedRoles);
                return userRepository.save(user)
                        .flatMap(savedUser -> {
                            CreateOperationCommand operationCommand = new CreateOperationCommand(
                                    OPERATION_NAMES.CHANGE_ROLE.getCode(),
                                    oldRoleCode,
                                    savedUser.getRoleCode(),
                                    LOGCREATED.DATE(),
                                    savedUser.getPharmaCode(),
                                    savedUser.getPharmaName(),
                                    savedUser.getUsername()
                            );
                            return feignPayload.createOperation(operationCommand).thenReturn(savedUser);
                        });
            });
        });
    }

    @Override
    public Mono<User> create(UserCreatedSecondCommand command) {

        // ========== 1. Validations d'entrée ==========
        FilePart filePart = command.image();
        if (filePart == null) {
            return Mono.error(new ExceptionResponse("Photo file is required"));
        }

        String originalFilename = filePart.filename();
        String contentType = filePart.headers().getContentType() != null
                ? filePart.headers().getContentType().toString()
                : null;

        if (!isValidImageType(contentType)) {
            return Mono.error(new ExceptionResponse(
                    "Invalid image type. Supported formats: JPEG, PNG, GIF, WebP, BMP, SVG"));
        }

        // ========== 2. Initialisation des chemins AVANT utilisation ==========
        if (rootImage == null) {
            if (baseStoragePath == null || photosPath == null || docsPath == null) {
                log.error("Storage configuration missing: baseStoragePath/photosPath/docsPath");
                return Mono.error(new ExceptionResponse("Storage system not properly initialized"));
            }
            rootImage = Path.of(baseStoragePath, photosPath).normalize().toAbsolutePath();
            rootDocs = Path.of(baseStoragePath, docsPath).normalize().toAbsolutePath();
            log.info("Storage paths initialized: rootImage={}, rootDocs={}", rootImage, rootDocs);
        }

        // ========== 3. Construction du nom de fichier ==========
        String fileExtension = getFileExtension(originalFilename, contentType);
        String cleanPhotoName = sanitizeFilename(
                command.username() != null ? command.username() : "user");

        String photoFileName = String.format(
                "PHOTO_%s_%s_%d%s",
                LOGCREATED.DATE().replaceAll("[\\s:]", "-"),
                cleanPhotoName,
                System.currentTimeMillis(),
                fileExtension);

        final Path destinationPhoto = rootImage.resolve(photoFileName).normalize().toAbsolutePath();
        log.info("Saving photo to: {}", destinationPhoto);

        // ========== 4. Sauvegarde du fichier (réactif, non-bloquant) ==========
        Mono<Void> saveFile = Mono.fromRunnable(() -> {
                    try {
                        if (!Files.exists(rootImage)) {
                            Files.createDirectories(rootImage);
                            log.info("Created directory: {}", rootImage);
                        }
                    } catch (IOException e) {
                        throw new RuntimeException("Cannot create storage directory: " + e.getMessage(), e);
                    }
                })
                .subscribeOn(Schedulers.boundedElastic())
                .then(DataBufferUtils.write(filePart.content(), destinationPhoto))
                .doOnSuccess(v -> log.info("Photo saved: {}", destinationPhoto))
                .doOnError(e -> log.error("Failed to save photo: {}", e.getMessage(), e))
                .then();

        // ========== 5. Génération du code user + insertion en base ==========
        return saveFile
                .then(userPayload.getCode())
                .flatMap(userCo -> {
                    User user1 = User.builder()
                            .userId(UUID.randomUUID().toString())
                            .userCode(userCo)
                            .fullname(command.fullname())
                            .phoneNo(command.phoneNo())
                            .roleCode(command.roleCode())
                            .roleName(command.roleName())
                            .pharmaName(command.pharmaName())
                            .pharmaCode(command.pharmaCode())
                            .username(command.username())
                            .password(this.passwordEncoder.encode(command.password()))
                            .status(STATUS.ENABLE.getCode())
                            .logCreatedAt(LOGCREATED.AT())
                            .logCreatedYear(LOGCREATED.YEAR())
                            .logCreatedMonth(LOGCREATED.MONTH())
                            .logCreatedDate(LOGCREATED.DATE())
                            .logUpdatedDate("")
                            .email(command.email())
                            .countryCode(command.countryCode())
                            .countryName(command.countryName())
                            .province(command.province())
                            .commune(command.commune())
                            .zone(command.zone())
                            .quarter(command.quarter())
                            .longitude(command.longitude())
                            .latitude(command.latitude())
                            .rayon(command.rayon())
                            .addressName(command.addressName())
                            .image(destinationPhoto.toString())
                            .build();

                    return template.insert(user1)
                            .onErrorResume(e -> {
                                log.error("Échec de la création: {}", e.getMessage(), e);
                                // Nettoyage du fichier si l'insertion échoue
                                return Mono.fromRunnable(() -> {
                                            try {
                                                Files.deleteIfExists(destinationPhoto);
                                            } catch (IOException ex) {
                                                log.warn("Could not delete orphan photo: {}", destinationPhoto);
                                            }
                                        })
                                        .subscribeOn(Schedulers.boundedElastic())
                                        .then(Mono.error(new RuntimeException(
                                                "Échec de la création: " + e.getMessage(), e)));
                            });
                });
    }

    private boolean isValidImageType(String contentType) {
        return contentType != null
                && contentType.startsWith("image/")
                && !contentType.equals("application/octet-stream");
    }

    private String getFileExtension(String filename, String contentType) {
        if (filename != null && filename.contains(".")) {
            String ext = filename.substring(filename.lastIndexOf(".")).toLowerCase();
            if (ext.matches("\\.(jpg|jpeg|png|gif|webp|bmp|svg)$")) {
                return ext;
            }
        }
        if (contentType != null) {
            return switch (contentType) {
                case "image/jpeg", "image/jpg" -> ".jpg";
                case "image/png" -> ".png";
                case "image/gif" -> ".gif";
                case "image/webp" -> ".webp";
                case "image/bmp" -> ".bmp";
                case "image/svg+xml" -> ".svg";
                default -> ".jpg";
            };
        }
        return ".jpg";
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return "unnamed";
        }
        String sanitized = filename.replaceAll("[^a-zA-Z0-9\\s-_]", "_").trim();
        if (sanitized.length() > 30) {
            sanitized = sanitized.substring(0, 30);
        }
        return sanitized.replaceAll("\\s+", "_");
    }
}









