package fr.orleans.m1miage.projectws.monprojetspringboot;

import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.MaitreDeStageDTO;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.ProfesseurDTO;
import fr.orleans.m1miage.projectws.monProjetExeptionsDTOs.dto.ResponsableAnneeDTO;
import fr.orleans.m1miage.projectws.monprojetspringboot.modele.FacadeGestionReunions;
import fr.orleans.m1miage.projectws.monprojetspringboot.modele.FacadeGestionUtilisateurs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
@EnableScheduling
public class MonProjetSpringBootApplication {

	@Autowired
	FacadeGestionUtilisateurs facadeGestionUtilisateurs;

	@Autowired
	PasswordEncoder passwordEncoder;

	@Autowired
	FacadeGestionReunions facadeGestionReunions;

	public static void main(String[] args) {
		SpringApplication.run(MonProjetSpringBootApplication.class, args);
	}

	@Bean
	public CommandLineRunner commandLineRunner(FacadeGestionUtilisateurs facade, FacadeGestionReunions facadeGestionReunions, PasswordEncoder passwordEncoder) {
		return args -> {
			facade.initialiserUtilisateurs();
			facadeGestionReunions.initReunions();
		};
	}
}
