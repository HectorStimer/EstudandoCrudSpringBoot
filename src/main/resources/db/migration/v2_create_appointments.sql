CREATE TABLE appointments (
                              id BIGSERIAL PRIMARY KEY,
                              date DATE NOT NULL,
                              hour TIME NOT NULL,
                              client_id BIGINT NOT NULL,
                              provider_id BIGINT NOT NULL,

                              CONSTRAINT fk_appointment_client
                                  FOREIGN KEY (client_id) REFERENCES users(id),

                              CONSTRAINT fk_appointment_provider
                                  FOREIGN KEY (provider_id) REFERENCES users(id),

                              CONSTRAINT uk_provider_time
                                  UNIQUE (provider_id, date, hour)
);