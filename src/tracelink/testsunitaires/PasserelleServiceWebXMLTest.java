// Projet tracelink - passerelle Java vers l'API TraceGPS
// Fichier : PasserelleServiceWebXMLTest.java
// Tests unitaires JUnit des services web (classe PasserelleServicesWebXML)
// Les tests utilisent une fausse API locale (FausseApiTraceGPS) : ils ne dépendent pas de l'API TraceGPS réelle

package tracelink.testsunitaires; 

import static org.junit.Assert.*;

import java.io.IOException;
import java.text.ParseException;
import java.util.Date;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import tracelink.classes.Outils;
import tracelink.classes.PasserelleServicesWebXML;
import tracelink.classes.PointDeTrace;

public class PasserelleServiceWebXMLTest {
	
	private static FausseApiTraceGPS api;
	private static String adresseApiReelle;

	@BeforeClass
	public static void demarrerFausseApi() throws IOException {
		api = new FausseApiTraceGPS();
		adresseApiReelle = PasserelleServicesWebXML.getAdresseHebergeur();
		PasserelleServicesWebXML.setAdresseHebergeur(api.getAdresse());
	}

	@AfterClass
	public static void arreterFausseApi() {
		PasserelleServicesWebXML.setAdresseHebergeur(adresseApiReelle);
		api.arreter();
	}

	@Before
	public void reinitialiserFausseApi() {
		api.reinitialiser();
	}

	@Test
	public void testConnecter() {
		api.quand("Connecter", "pseudo=admin", "mdpSha1=adminnnnnnnn").repond("Erreur : authentification incorrecte.");
		api.quand("Connecter", "pseudo=admin", "mdpSha1=" + Outils.sha1("mdpadmin")).repond("Administrateur authentifié.");
		api.quand("Connecter", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateur")).repond("Utilisateur authentifié.");

		String msg = PasserelleServicesWebXML.connecter("admin", "adminnnnnnnn");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXML.connecter("admin", Outils.sha1("mdpadmin"));
		assertEquals("Administrateur authentifié.", msg);
		
		msg = PasserelleServicesWebXML.connecter("europa", Outils.sha1("mdputilisateur"));
		assertEquals("Utilisateur authentifié.", msg);
	}
		
	@Test
	public void testCreerUnUtilisateur() {
		api.quand("CreerUnUtilisateur", "pseudo=jim", "adrMail=delasalle.sio.eleves@gmail.com", "numTel=1122334455")
			.repond("Erreur : pseudo trop court (8 car minimum) ou déjà existant.");
		api.quand("CreerUnUtilisateur", "pseudo=turlututu", "adrMail=delasalle.sio.elevesgmail.com", "numTel=1122334455")
			.repond("Erreur : adresse mail incorrecte ou déjà existante.");
		api.quand("CreerUnUtilisateur", "pseudo=turlututu", "adrMail=delasalle.sio.eleves@gmailcom", "numTel=1122334455")
			.repond("Erreur : adresse mail incorrecte ou déjà existante.");
		api.quand("CreerUnUtilisateur", "pseudo=turlututu", "adrMail=delasalle.sio.eleves@gmail.com", "numTel=1122334455")
			.repond("Erreur : adresse mail incorrecte ou déjà existante.");
		api.quand("CreerUnUtilisateur", "pseudo=turlututu", "adrMail=delasallesioeleves@gmail.com", "numTel=1122334455")
			.repond("Enregistrement effectué ; vous allez recevoir un courriel avec votre mot de passe.");
		api.quand("CreerUnUtilisateur", "pseudo=turlututu", "adrMail=de.la.salle.sio.eleves@gmail.com", "numTel=1122334455")
			.repond("Erreur : pseudo trop court (8 car minimum) ou déjà existant.");

		String msg = PasserelleServicesWebXML.creerUnUtilisateur("jim", "delasalle.sio.eleves@gmail.com", "1122334455");
		assertEquals("Erreur : pseudo trop court (8 car minimum) ou déjà existant.", msg);
		
		msg = PasserelleServicesWebXML.creerUnUtilisateur("turlututu", "delasalle.sio.elevesgmail.com", "1122334455");
		assertEquals("Erreur : adresse mail incorrecte ou déjà existante.", msg);

		msg = PasserelleServicesWebXML.creerUnUtilisateur("turlututu", "delasalle.sio.eleves@gmailcom", "1122334455");
		assertEquals("Erreur : adresse mail incorrecte ou déjà existante.", msg);
		
		msg = PasserelleServicesWebXML.creerUnUtilisateur("turlututu", "delasalle.sio.eleves@gmail.com", "1122334455");
		assertEquals("Erreur : adresse mail incorrecte ou déjà existante.", msg);
		
		msg = PasserelleServicesWebXML.creerUnUtilisateur("turlututu", "delasallesioeleves@gmail.com", "1122334455");
		assertEquals("Enregistrement effectué ; vous allez recevoir un courriel avec votre mot de passe.", msg);
		
		msg = PasserelleServicesWebXML.creerUnUtilisateur("turlututu", "de.la.salle.sio.eleves@gmail.com", "1122334455");
		assertEquals("Erreur : pseudo trop court (8 car minimum) ou déjà existant.", msg);	
	}
	
	@Test
	public void testSupprimerUnUtilisateur() {
		api.quand("SupprimerUnUtilisateur", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateurrrrrr"), "pseudoAsupprimer=toto")
			.repond("Erreur : authentification incorrecte.");
		api.quand("SupprimerUnUtilisateur", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateur"), "pseudoAsupprimer=toto")
			.repond("Erreur : authentification incorrecte.");
		api.quand("SupprimerUnUtilisateur", "pseudo=admin", "mdpSha1=" + Outils.sha1("mdpadminnnnn"), "pseudoAsupprimer=toto")
			.repond("Erreur : authentification incorrecte.");
		api.quand("SupprimerUnUtilisateur", "pseudo=admin", "mdpSha1=" + Outils.sha1("mdpadmin"), "pseudoAsupprimer=toto")
			.repond("Erreur : pseudo utilisateur inexistant.");
		api.quand("SupprimerUnUtilisateur", "pseudo=admin", "mdpSha1=" + Outils.sha1("mdpadmin"), "pseudoAsupprimer=neon")
			.repond("Erreur : suppression impossible ; cet utilisateur possède encore des traces.");
		api.quand("SupprimerUnUtilisateur", "pseudo=admin", "mdpSha1=" + Outils.sha1("mdpadmin"), "pseudoAsupprimer=turlututu")
			.repond("Suppression effectuée ; un courriel va être envoyé à l'utilisateur.");

		String msg;
		msg = PasserelleServicesWebXML.supprimerUnUtilisateur("europa", Outils.sha1("mdputilisateurrrrrr"), "toto");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXML.supprimerUnUtilisateur("europa", Outils.sha1("mdputilisateur"), "toto");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXML.supprimerUnUtilisateur("admin", Outils.sha1("mdpadminnnnn"), "toto");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXML.supprimerUnUtilisateur("admin", Outils.sha1("mdpadmin"), "toto");
		assertEquals("Erreur : pseudo utilisateur inexistant.", msg);
		
		msg = PasserelleServicesWebXML.supprimerUnUtilisateur("admin", Outils.sha1("mdpadmin"), "neon");
		assertEquals("Erreur : suppression impossible ; cet utilisateur possède encore des traces.", msg);	
		
		msg = PasserelleServicesWebXML.supprimerUnUtilisateur("admin", Outils.sha1("mdpadmin"), "turlututu");
		assertEquals("Suppression effectuée ; un courriel va être envoyé à l'utilisateur.", msg);	
	}
	
	@Test
	public void testChangerDeMdp() {
		api.quand("ChangerDeMdp", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateur"), "nouveauMdp=passepasse", "confirmationMdp=passepassepasse")
			.repond("Erreur : le nouveau mot de passe et sa confirmation sont différents.");
		api.quand("ChangerDeMdp", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateurrrr"), "nouveauMdp=passepasse", "confirmationMdp=passepasse")
			.repond("Erreur : authentification incorrecte.");
		api.quand("ChangerDeMdp", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateur"), "nouveauMdp=mdputilisateurrrr", "confirmationMdp=mdputilisateurrrr")
			.repond("Enregistrement effectué ; vous allez recevoir un courriel de confirmation.");
		api.quand("ChangerDeMdp", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateurrrr"), "nouveauMdp=mdputilisateur", "confirmationMdp=mdputilisateur")
			.repond("Enregistrement effectué ; vous allez recevoir un courriel de confirmation.");

		String msg = PasserelleServicesWebXML.changerDeMdp("europa", Outils.sha1("mdputilisateur"), "passepasse", "passepassepasse");
		assertEquals("Erreur : le nouveau mot de passe et sa confirmation sont différents.", msg);
		
		msg = PasserelleServicesWebXML.changerDeMdp("europa", Outils.sha1("mdputilisateurrrr"), "passepasse", "passepasse");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXML.changerDeMdp("europa", Outils.sha1("mdputilisateur"), "mdputilisateurrrr", "mdputilisateurrrr");
		assertEquals("Enregistrement effectué ; vous allez recevoir un courriel de confirmation.", msg);
		
		msg = PasserelleServicesWebXML.changerDeMdp("europa", Outils.sha1("mdputilisateurrrr"), "mdputilisateur", "mdputilisateur");
		assertEquals("Enregistrement effectué ; vous allez recevoir un courriel de confirmation.", msg);
	}	

	@Test
	public void testDemanderMdp() {
		api.quand("DemanderMdp", "pseudo=jim").repond("Erreur : pseudo inexistant.");
		api.quand("DemanderMdp", "pseudo=europa").repond("Vous allez recevoir un courriel avec votre nouveau mot de passe.");

		String msg = PasserelleServicesWebXML.demanderMdp("jim");
		assertEquals("Erreur : pseudo inexistant.", msg);
		
		msg = PasserelleServicesWebXML.demanderMdp("europa");
		assertEquals("Vous allez recevoir un courriel avec votre nouveau mot de passe.", msg);
	}

	@Test
	public void testDemanderUneAutorisation() {
		fail("Not yet implemented");	
	}	
	
	@Test
	public void testRetirerUneAutorisation() {
		fail("Not yet implemented");
	}
	
	@Test
	public void testEnvoyerPosition() throws ParseException {
		String[] position = {"dateHeure=2018-01-24 13:42:21", "latitude=48.15", "longitude=-1.68", "altitude=50.0", "rythmeCardio=80"};
		api.quand("EnvoyerPosition", avec(position, "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateurrrrrr"), "idTrace=23"))
			.repond("Erreur : authentification incorrecte.");
		api.quand("EnvoyerPosition", avec(position, "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "idTrace=2333"))
			.repond("Erreur : le numéro de trace n'existe pas.");
		api.quand("EnvoyerPosition", avec(position, "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "idTrace=22"))
			.repond("Erreur : le numéro de trace ne correspond pas à cet utilisateur.");
		api.quand("EnvoyerPosition", avec(position, "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "idTrace=4"))
			.repond("Point créé.");

		Date laDate = Outils.convertirEnDateHeure("24/01/2018 13:42:21");
		
		PointDeTrace lePoint = new PointDeTrace(23, 0, 48.15, -1.68, 50, laDate, 80);
		String msg = PasserelleServicesWebXML.envoyerPosition("europa", Outils.sha1("mdputilisateurrrrrr"), lePoint);
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		lePoint = new PointDeTrace(2333, 0, 48.15, -1.68, 50, laDate, 80);
		msg = PasserelleServicesWebXML.envoyerPosition("europa", Outils.sha1("mdputilisateur"), lePoint);
		assertEquals("Erreur : le numéro de trace n'existe pas.", msg);
		
		lePoint = new PointDeTrace(22, 0, 48.15, -1.68, 50, laDate, 80);
		msg = PasserelleServicesWebXML.envoyerPosition("europa", Outils.sha1("mdputilisateur"), lePoint);
		assertEquals("Erreur : le numéro de trace ne correspond pas à cet utilisateur.", msg);	
		
		lePoint = new PointDeTrace(4, 0, 48.15, -1.68, 50, laDate, 80);
		msg = PasserelleServicesWebXML.envoyerPosition("europa", Outils.sha1("mdputilisateur"), lePoint);
		assertEquals("Point créé.", msg);	

	}

	@Test
	public void testDemarrerEnregistrementParcours() {
		fail("Not yet implemented");
	}

	@Test
	public void testArreterEnregistrementParcours() {
		fail("Not yet implemented");
	}
	
	@Test
	public void testSupprimerUnUnParcours() {
		fail("Not yet implemented");
	}
	
	// paramètres propres à un appel + paramètres communs à plusieurs appels
	private static String[] avec(String[] communs, String... autres) {
		String[] tous = new String[communs.length + autres.length];
		System.arraycopy(autres, 0, tous, 0, autres.length);
		System.arraycopy(communs, 0, tous, autres.length, communs.length);
		return tous;
	}

} // fin du test
