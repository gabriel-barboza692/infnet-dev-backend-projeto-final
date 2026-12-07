package br.edu.infnet.backend.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CirculacaoConfig {
  @Bean
  public Clock relogioDaBiblioteca(@Value("${biblioteca.circulacao.fuso-horario}") String fusoHorario) {
    return Clock.system(ZoneId.of(fusoHorario));
  }
}
