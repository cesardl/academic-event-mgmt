package com.eventosfisi.speaker.infrastructure;

import com.eventosfisi.speaker.application.FileStorageException;
import com.eventosfisi.speaker.application.SpeakerFileStorage;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Keeps files in one folder of an SFTP server under generated names, so names from users never become
 * paths. Opens one connection per operation.
 */
@Component
class SftpSpeakerFileStorage implements SpeakerFileStorage {

    private static final Logger LOG = LoggerFactory.getLogger(SftpSpeakerFileStorage.class);
    private static final int TIMEOUT_MILLIS = 5000;

    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final String directory;

    SftpSpeakerFileStorage(@Value("${eventosfisi.sftp.host}") String host,
            @Value("${eventosfisi.sftp.port}") int port,
            @Value("${eventosfisi.sftp.username}") String username,
            @Value("${eventosfisi.sftp.password}") String password,
            @Value("${eventosfisi.sftp.directory}") String directory) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.directory = directory;
    }

    @Override
    public String save(byte[] content, String extension) {
        var name = UUID.randomUUID() + "." + extension;
        return connected(sftp -> {
            try {
                sftp.put(new ByteArrayInputStream(content), name);
            } catch (SftpException exception) {
                removeIncomplete(sftp, name, exception);
                throw exception;
            }
            return name;
        });
    }

    @Override
    public Optional<byte[]> read(String name) {
        return connected(sftp -> {
            var content = new ByteArrayOutputStream();
            try {
                sftp.get(name, content);
            } catch (SftpException exception) {
                if (exception.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                    LOG.warn("The stored file {} is missing", name);
                    return Optional.empty();
                }
                throw exception;
            }
            return Optional.of(content.toByteArray());
        });
    }

    @Override
    public void delete(String name) {
        try {
            connected(sftp -> {
                sftp.rm(name);
                return null;
            });
        } catch (FileStorageException exception) {
            LOG.warn("Could not delete the unused file {}", name, exception);
        }
    }

    private <T> T connected(Operation<T> operation) {
        Session session = null;
        try {
            session = new JSch().getSession(username, host, port);
            session.setPassword(password);
            session.setConfig("PreferredAuthentications", "password");
            // ponytail: any server key is accepted. Fine on localhost or a private Docker network; to
            // reach a server through any other network, check its key with JSch.setKnownHosts.
            session.setConfig("StrictHostKeyChecking", "no");
            session.setTimeout(TIMEOUT_MILLIS);
            session.connect();
            var sftp = (ChannelSftp) session.openChannel("sftp");
            sftp.connect(TIMEOUT_MILLIS);
            sftp.cd(directory);
            return operation.run(sftp);
        } catch (JSchException | SftpException exception) {
            throw new FileStorageException(exception);
        } finally {
            if (session != null) {
                session.disconnect();
            }
        }
    }

    private static void removeIncomplete(ChannelSftp sftp, String name, SftpException reason) {
        try {
            sftp.rm(name);
        } catch (SftpException exception) {
            reason.addSuppressed(exception);
        }
    }

    private interface Operation<T> {

        T run(ChannelSftp sftp) throws SftpException;
    }
}
