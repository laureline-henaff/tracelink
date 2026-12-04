// Projet tracelink - passerelle Java vers l'API TraceGPS
// Fichier : PasserelleServiceWebXMLTestCorentin.java
// Tests unitaires JUnit des services web (fichier de test de Corentin)
// Les tests utilisent une fausse API locale (FausseApiTraceGPS) : ils ne dépendent pas de l'API TraceGPS réelle

package tracelink.testsunitaires;

import static org.junit.Assert.*;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import tracelink.classes.Outils;
import tracelink.classes.PasserelleServicesWebXMLCorentin;
import tracelink.classes.PointDeTrace;
import tracelink.classes.Trace;
import tracelink.classes.Utilisateur;

public class PasserelleServiceWebXMLTestCorentin {
	
	private static FausseApiTraceGPS api;
	private static String adresseApiReelle;

	@BeforeClass
	public static void demarrerFausseApi() throws IOException {
		api = new FausseApiTraceGPS();
		adresseApiReelle = PasserelleServicesWebXMLCorentin.getAdresseHebergeur();
		PasserelleServicesWebXMLCorentin.setAdresseHebergeur(api.getAdresse());
	}

	@AfterClass
	public static void arreterFausseApi() {
		PasserelleServicesWebXMLCorentin.setAdresseHebergeur(adresseApiReelle);
		api.arreter();
	}

	@Before
	public void reinitialiserFausseApi() {
		api.reinitialiser();
	}

	@Test
	public void testConnecter() {
		api.quand("Connecter", "pseudo=admin", "mdp=adminnnnnnnn").repond("Erreur : authentification incorrecte.");
		api.quand("Connecter", "pseudo=admin", "mdp=" + Outils.sha1("mdpadmin")).repond("Administrateur authentifié.");
		api.quand("Connecter", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur")).repond("Utilisateur authentifié.");

		String msg = PasserelleServicesWebXMLCorentin.connecter("admin", "adminnnnnnnn");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.connecter("admin", Outils.sha1("mdpadmin"));
		assertEquals("Administrateur authentifié.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.connecter("europa", Outils.sha1("mdputilisateur"));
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

		String msg = PasserelleServicesWebXMLCorentin.creerUnUtilisateur("jim", "delasalle.sio.eleves@gmail.com", "1122334455");
		assertEquals("Erreur : pseudo trop court (8 car minimum) ou déjà existant.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.creerUnUtilisateur("turlututu", "delasalle.sio.elevesgmail.com", "1122334455");
		assertEquals("Erreur : adresse mail incorrecte ou déjà existante.", msg);

		msg = PasserelleServicesWebXMLCorentin.creerUnUtilisateur("turlututu", "delasalle.sio.eleves@gmailcom", "1122334455");
		assertEquals("Erreur : adresse mail incorrecte ou déjà existante.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.creerUnUtilisateur("turlututu", "delasalle.sio.eleves@gmail.com", "1122334455");
		assertEquals("Erreur : adresse mail incorrecte ou déjà existante.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.creerUnUtilisateur("turlututu", "delasallesioeleves@gmail.com", "1122334455");
		assertEquals("Enregistrement effectué ; vous allez recevoir un courriel avec votre mot de passe.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.creerUnUtilisateur("turlututu", "de.la.salle.sio.eleves@gmail.com", "1122334455");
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
		msg = PasserelleServicesWebXMLCorentin.supprimerUnUtilisateur("europa", Outils.sha1("mdputilisateurrrrrr"), "toto");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.supprimerUnUtilisateur("europa", Outils.sha1("mdputilisateur"), "toto");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.supprimerUnUtilisateur("admin", Outils.sha1("mdpadminnnnn"), "toto");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.supprimerUnUtilisateur("admin", Outils.sha1("mdpadmin"), "toto");
		assertEquals("Erreur : pseudo utilisateur inexistant.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.supprimerUnUtilisateur("admin", Outils.sha1("mdpadmin"), "neon");
		assertEquals("Erreur : suppression impossible ; cet utilisateur possède encore des traces.", msg);	
		
		msg = PasserelleServicesWebXMLCorentin.supprimerUnUtilisateur("admin", Outils.sha1("mdpadmin"), "turlututu");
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

		String msg = PasserelleServicesWebXMLCorentin.changerDeMdp("europa", Outils.sha1("mdputilisateur"), "passepasse", "passepassepasse");
		assertEquals("Erreur : le nouveau mot de passe et sa confirmation sont différents.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.changerDeMdp("europa", Outils.sha1("mdputilisateurrrr"), "passepasse", "passepasse");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.changerDeMdp("europa", Outils.sha1("mdputilisateur"), "mdputilisateurrrr", "mdputilisateurrrr");
		assertEquals("Enregistrement effectué ; vous allez recevoir un courriel de confirmation.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.changerDeMdp("europa", Outils.sha1("mdputilisateurrrr"), "mdputilisateur", "mdputilisateur");
		assertEquals("Enregistrement effectué ; vous allez recevoir un courriel de confirmation.", msg);
	}	

	@Test
	public void testDemanderMdp() {
		api.quand("DemanderMdp", "pseudo=jim").repond("Erreur : pseudo inexistant.");
		api.quand("DemanderMdp", "pseudo=europa").repond("Vous allez recevoir un courriel de confirmation avec votre nouveau mot de passe.");

		String msg = PasserelleServicesWebXMLCorentin.demanderMdp("jim");
		assertEquals("Erreur : pseudo inexistant.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.demanderMdp("europa");
		assertEquals("Vous allez recevoir un courriel de confirmation avec votre nouveau mot de passe.", msg);
	}

	@Test
	public void testDemanderUneAutorisation() {
		api.quand("DemanderUneAutorisation", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateurrrrrr"), "pseudoDestinataire=toto", "texteMessage=", "nomPrenom=")
			.repond("Erreur : données incomplètes.");
		api.quand("DemanderUneAutorisation", "pseudo=luna", "mdp=" + Outils.sha1("mdputilisateurrrrrr"), "pseudoDestinataire=toto", "texteMessage=coucou", "nomPrenom=charles-edouard")
			.repond("Erreur : authentification incorrecte.");
		api.quand("DemanderUneAutorisation", "pseudo=luna", "mdp=" + Outils.sha1("mdputilisateur"), "pseudoDestinataire=totoo", "texteMessage=coucou", "nomPrenom=charles-edouard")
			.repond("Erreur : pseudo utilisateur inexistant.");
		api.quand("DemanderUneAutorisation", "pseudo=luna", "mdp=" + Outils.sha1("mdputilisateur"), "pseudoDestinataire=galileo", "texteMessage=coucou", "nomPrenom=charles-edouard")
			.repond("galileo va recevoir un courriel avec votre demande.");

		String msg = PasserelleServicesWebXMLCorentin.demanderUneAutorisation("europa", Outils.sha1("mdputilisateurrrrrr"), "toto", "", "");
		assertEquals("Erreur : données incomplètes.", msg);

		msg = PasserelleServicesWebXMLCorentin.demanderUneAutorisation("luna", Outils.sha1("mdputilisateurrrrrr"), "toto", "coucou", "charles-edouard");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.demanderUneAutorisation("luna", Outils.sha1("mdputilisateur"), "totoo", "coucou", "charles-edouard");
		assertEquals("Erreur : pseudo utilisateur inexistant.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.demanderUneAutorisation("luna", Outils.sha1("mdputilisateur"), "galileo", "coucou", "charles-edouard");
		assertEquals("galileo va recevoir un courriel avec votre demande.", msg);	
	}

	@Test
	public void testRetirerUneAutorisation() {
		api.quand("RetirerUneAutorisation", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateurrrrrr"), "pseudoARetirer=galileo", "texteMessage=salut")
			.repond("Erreur : authentification incorrecte.");
		api.quand("RetirerUneAutorisation", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "pseudoARetirer=totoo", "texteMessage=salut")
			.repond("Erreur : pseudo utilisateur inexistant.");
		api.quand("RetirerUneAutorisation", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "pseudoARetirer=galileo", "texteMessage=salut")
			.repond("Autorisation supprimée ; galileo va recevoir un courriel de notification.");
		
		String msg = PasserelleServicesWebXMLCorentin.retirerUneAutorisation("europa", Outils.sha1("mdputilisateurrrrrr"), "galileo", "salut");
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.retirerUneAutorisation("europa", Outils.sha1("mdputilisateur"), "totoo", "salut");
		assertEquals("Erreur : pseudo utilisateur inexistant.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.retirerUneAutorisation("europa", Outils.sha1("mdputilisateur"), "galileo", "salut");
		assertEquals("Autorisation supprimée ; galileo va recevoir un courriel de notification.", msg);
	}
	
	@Test
	public void testEnvoyerPosition() throws ParseException {
		String[] position = {"dateHeure=2018-01-24 13:43:23", "latitude=48.15", "longitude=-1.68", "altitude=50.0", "rythmeCardio=80"};
		api.quand("EnvoyerPosition", avec(position, "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateurrrrrr"), "idTrace=23"))
			.repond("Erreur : authentification incorrecte.");
		api.quand("EnvoyerPosition", avec(position, "pseudo=callisto", "mdp=13e3668bbee30b004380052b086457b014504b3e", "idTrace=2333"))
			.repond("Erreur : le numéro de trace n'existe pas.");
		api.quand("EnvoyerPosition", avec(position, "pseudo=callisto", "mdp=13e3668bbee30b004380052b086457b014504b3e", "idTrace=23"))
			.repond("Erreur : le numéro de trace ne correspond pas à cet utilisateur.");
		api.quand("EnvoyerPosition", avec(position, "pseudo=galileo", "mdp=13e3668bbee30b004380052b086457b014504b3e", "idTrace=24"))
			.repond("Point créé.");

		Date laDate = Outils.convertirEnDateHeure("24/01/2018 13:43:23");
		
		PointDeTrace lePoint = new PointDeTrace(23, 0, 48.15, -1.68, 50, laDate, 80);
		String msg = PasserelleServicesWebXMLCorentin.envoyerPosition("europa", Outils.sha1("mdputilisateurrrrrr"), lePoint);
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		lePoint = new PointDeTrace(2333, 0, 48.15, -1.68, 50, laDate, 80);
		msg = PasserelleServicesWebXMLCorentin.envoyerPosition("callisto", "13e3668bbee30b004380052b086457b014504b3e", lePoint);
		assertEquals("Erreur : le numéro de trace n'existe pas.", msg);
		
		lePoint = new PointDeTrace(23, 0, 48.15, -1.68, 50, laDate, 80);
		msg = PasserelleServicesWebXMLCorentin.envoyerPosition("callisto","13e3668bbee30b004380052b086457b014504b3e", lePoint);
		assertEquals("Erreur : le numéro de trace ne correspond pas à cet utilisateur.", msg);	
		
		lePoint = new PointDeTrace(24, 1, 48.15, -1.68, 50, laDate, 80);
		msg = PasserelleServicesWebXMLCorentin.envoyerPosition("galileo", "13e3668bbee30b004380052b086457b014504b3e", lePoint);
		assertEquals("Point créé.", msg);	
	}

	@Test
	public void testDemarrerEnregistrementParcours() {
		api.quand("DemarrerEnregistrementParcours", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateurrrrrr"))
			.repond("Erreur : authentification incorrecte.");
		api.quand("DemarrerEnregistrementParcours", "pseudo=galileo", "mdp=" + Outils.sha1("mdputilisateur"))
			.repond("Trace créée.", "<trace><id>25</id><dateDebut>2018-01-24 13:43:23</dateDebut><terminee>0</terminee><idUtilisateur>7</idUtilisateur></trace>");

		Trace laTrace = new Trace();
		String msg = PasserelleServicesWebXMLCorentin.demarrerEnregistrementParcours("europa", Outils.sha1("mdputilisateurrrrrr"), laTrace);
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		laTrace = new Trace();
		msg = PasserelleServicesWebXMLCorentin.demarrerEnregistrementParcours("galileo", Outils.sha1("mdputilisateur"), laTrace);
		assertEquals("Trace créée.", msg);	
		assertEquals(25, laTrace.getId());
		assertEquals("2018-01-24 13:43:23", Outils.formaterDateHeureUS(laTrace.getDateHeureDebut()));
		assertEquals(false, laTrace.getTerminee());
		assertEquals(7, laTrace.getIdUtilisateur());
	}

	@Test
	public void testArreterEnregistrementParcours() {
		api.quand("ArreterEnregistrementParcours", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateurrrrrr"), "idTrace=4")
			.repond("Erreur : authentification incorrecte.");
		api.quand("ArreterEnregistrementParcours", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "idTrace=2333")
			.repond("Erreur : parcours inexistant.");
		api.quand("ArreterEnregistrementParcours", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "idTrace=22")
			.repond("Erreur : vous n'êtes pas le propriétaire de ce parcours.");
		api.quand("ArreterEnregistrementParcours", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "idTrace=4")
			.repond("Enregistrement terminé.");
		
		String msg = PasserelleServicesWebXMLCorentin.arreterEnregistrementParcours("europa", Outils.sha1("mdputilisateurrrrrr"), 4);
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.arreterEnregistrementParcours("europa", Outils.sha1("mdputilisateur"), 2333);
		assertEquals("Erreur : parcours inexistant.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.arreterEnregistrementParcours("europa", Outils.sha1("mdputilisateur"), 22);
		assertEquals("Erreur : vous n'êtes pas le propriétaire de ce parcours.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.arreterEnregistrementParcours("europa", Outils.sha1("mdputilisateur"), 4);
		assertEquals("Enregistrement terminé.", msg);
	}
	
	@Test
	public void testSupprimerUnUnParcours() {
		api.quand("SupprimerUnParcours", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateurrrrrr"), "idTrace=10")
			.repond("Erreur : authentification incorrecte.");
		api.quand("SupprimerUnParcours", "pseudo=indigo", "mdp=13e3668bbee30b004380052b086457b014504b3e", "idTrace=100")
			.repond("Erreur : parcours inexistant.");
		api.quand("SupprimerUnParcours", "pseudo=indigo", "mdp=13e3668bbee30b004380052b086457b014504b3e", "idTrace=22")
			.repond("Erreur : vous n'êtes pas le propriétaire de ce parcours.");
		api.quand("SupprimerUnParcours", "pseudo=indigo", "mdp=13e3668bbee30b004380052b086457b014504b3e", "idTrace=9")
			.repond("Parcours supprimé.");

		String msg = PasserelleServicesWebXMLCorentin.supprimerUnParcours("europa", Outils.sha1("mdputilisateurrrrrr"), 10);
		assertEquals("Erreur : authentification incorrecte.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.supprimerUnParcours("indigo", "13e3668bbee30b004380052b086457b014504b3e", 100);
		assertEquals("Erreur : parcours inexistant.", msg);
		
		msg = PasserelleServicesWebXMLCorentin.supprimerUnParcours("indigo", "13e3668bbee30b004380052b086457b014504b3e", 22);
		assertEquals("Erreur : vous n'êtes pas le propriétaire de ce parcours.", msg);	
		
		msg = PasserelleServicesWebXMLCorentin.supprimerUnParcours("indigo", "13e3668bbee30b004380052b086457b014504b3e", 9);
		assertEquals("Parcours supprimé.", msg);	
	}

	// deux utilisateurs au format renvoyé par l'API (le second n'a encore aucune trace)
	private static final String DEUX_UTILISATEURS = "<lesUtilisateurs>"
		+ "<utilisateur><id>2</id><pseudo>callisto</pseudo><adrMail>delasalle.sio.eleves@gmail.com</adrMail><numTel>22.33.44.55.66</numTel>"
		+ "<niveau>1</niveau><dateCreation>2018-01-19 20:11:24</dateCreation><nbTraces>2</nbTraces><dateDerniereTrace>2018-01-19 13:08:48</dateDerniereTrace></utilisateur>"
		+ "<utilisateur><id>5</id><pseudo>galileo</pseudo><adrMail>galileo@gmail.com</adrMail><numTel>11.22.33.44.55</numTel>"
		+ "<niveau>1</niveau><dateCreation>2018-01-20 08:00:00</dateCreation><nbTraces>0</nbTraces></utilisateur>"
		+ "</lesUtilisateurs>";
	
	// vérifie que la collection contient les deux utilisateurs de DEUX_UTILISATEURS
	private static void verifierDeuxUtilisateurs(ArrayList<Utilisateur> lesUtilisateurs) {
		assertEquals(2, lesUtilisateurs.size());
		Utilisateur callisto = lesUtilisateurs.get(0);
		assertEquals(2, callisto.getId());
		assertEquals("callisto", callisto.getPseudo());
		assertEquals("", callisto.getMdpSha1());
		assertEquals("delasalle.sio.eleves@gmail.com", callisto.getAdrMail());
		assertEquals("22.33.44.55.66", callisto.getNumTel());
		assertEquals(1, callisto.getNiveau());
		assertEquals("2018-01-19 20:11:24", Outils.formaterDateHeureUS(callisto.getDateCreation()));
		assertEquals(2, callisto.getNbTraces());
		assertEquals("2018-01-19 13:08:48", Outils.formaterDateHeureUS(callisto.getDateDerniereTrace()));
		Utilisateur galileo = lesUtilisateurs.get(1);
		assertEquals("galileo", galileo.getPseudo());
		assertEquals(0, galileo.getNbTraces());
		assertNull(galileo.getDateDerniereTrace());
	}
	
	@Test
	public void testGetLesUtilisateursQueJautorise() {
		api.quand("GetLesUtilisateursQueJautorise", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateurrrrrr"))
			.repond("Erreur : authentification incorrecte.");
		api.quand("GetLesUtilisateursQueJautorise", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateur"))
			.repond("2 autorisation(s) accordée(s) par europa.", DEUX_UTILISATEURS);
		
		ArrayList<Utilisateur> lesUtilisateurs = new ArrayList<Utilisateur>();
		String msg = PasserelleServicesWebXMLCorentin.getLesUtilisateursQueJautorise("europa", Outils.sha1("mdputilisateurrrrrr"), lesUtilisateurs);
		assertEquals("Erreur : authentification incorrecte.", msg);
		assertEquals(0, lesUtilisateurs.size());
		
		msg = PasserelleServicesWebXMLCorentin.getLesUtilisateursQueJautorise("europa", Outils.sha1("mdputilisateur"), lesUtilisateurs);
		assertEquals("2 autorisation(s) accordée(s) par europa.", msg);
		verifierDeuxUtilisateurs(lesUtilisateurs);
	}
	
	@Test
	public void testGetLesUtilisateursQuiMautorisent() {
		api.quand("GetLesUtilisateursQuiMautorisent", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateurrrrrr"))
			.repond("Erreur : authentification incorrecte.");
		api.quand("GetLesUtilisateursQuiMautorisent", "pseudo=europa", "mdpSha1=" + Outils.sha1("mdputilisateur"))
			.repond("2 autorisation(s) accordée(s) à europa.", DEUX_UTILISATEURS);
		
		ArrayList<Utilisateur> lesUtilisateurs = new ArrayList<Utilisateur>();
		String msg = PasserelleServicesWebXMLCorentin.getLesUtilisateursQuiMautorisent("europa", Outils.sha1("mdputilisateurrrrrr"), lesUtilisateurs);
		assertEquals("Erreur : authentification incorrecte.", msg);
		assertEquals(0, lesUtilisateurs.size());
		
		msg = PasserelleServicesWebXMLCorentin.getLesUtilisateursQuiMautorisent("europa", Outils.sha1("mdputilisateur"), lesUtilisateurs);
		assertEquals("2 autorisation(s) accordée(s) à europa.", msg);
		verifierDeuxUtilisateurs(lesUtilisateurs);
	}
	
	@Test
	public void testGetLesParcoursDunUtilisateur() {
		api.quand("GetLesParcoursDunUtilisateur", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateurrrrrr"), "pseudoConsulte=callisto")
			.repond("Erreur : authentification incorrecte.");
		api.quand("GetLesParcoursDunUtilisateur", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "pseudoConsulte=callisto")
			.repond("2 trace(s) pour l'utilisateur callisto", "<lesTraces>"
				+ "<trace><id>2</id><dateHeureDebut>2018-01-19 13:08:48</dateHeureDebut><terminee>1</terminee>"
				+ "<dateHeureFin>2018-01-19 13:11:48</dateHeureFin><distance>1.2</distance><idUtilisateur>2</idUtilisateur></trace>"
				+ "<trace><id>1</id><dateHeureDebut>2018-01-19 13:08:48</dateHeureDebut><terminee>0</terminee>"
				+ "<distance>0.5</distance><idUtilisateur>2</idUtilisateur></trace>"
				+ "</lesTraces>");
		
		ArrayList<Trace> lesTraces = new ArrayList<Trace>();
		String msg = PasserelleServicesWebXMLCorentin.getLesParcoursDunUtilisateur("europa", Outils.sha1("mdputilisateurrrrrr"), "callisto", lesTraces);
		assertEquals("Erreur : authentification incorrecte.", msg);
		assertEquals(0, lesTraces.size());
		
		msg = PasserelleServicesWebXMLCorentin.getLesParcoursDunUtilisateur("europa", Outils.sha1("mdputilisateur"), "callisto", lesTraces);
		assertEquals("2 trace(s) pour l'utilisateur callisto", msg);
		assertEquals(2, lesTraces.size());
		Trace laTrace = lesTraces.get(0);
		assertEquals(2, laTrace.getId());
		assertEquals("2018-01-19 13:08:48", Outils.formaterDateHeureUS(laTrace.getDateHeureDebut()));
		assertEquals(true, laTrace.getTerminee());
		assertEquals("2018-01-19 13:11:48", Outils.formaterDateHeureUS(laTrace.getDateHeureFin()));
		assertEquals(2, laTrace.getIdUtilisateur());
		laTrace = lesTraces.get(1);
		assertEquals(1, laTrace.getId());
		assertEquals(false, laTrace.getTerminee());
		assertNull(laTrace.getDateHeureFin());
	}
	
	@Test
	public void testGetUnParcoursEtSesPoints() {
		api.quand("GetUnParcoursEtSesPoints", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateurrrrrr"), "idTrace=2")
			.repond("Erreur : authentification incorrecte.");
		api.quand("GetUnParcoursEtSesPoints", "pseudo=europa", "mdp=" + Outils.sha1("mdputilisateur"), "idTrace=2")
			.repond("Données de la trace demandée.", 
				"<trace><id>2</id><dateHeureDebut>2018-01-19 13:08:48</dateHeureDebut><terminee>1</terminee>"
				+ "<dateHeureFin>2018-01-19 13:11:48</dateHeureFin><idUtilisateur>2</idUtilisateur></trace>"
				+ "<point><idPoint>1</idPoint><latitude>48.2109</latitude><longitude>-1.5535</longitude><altitude>60</altitude>"
				+ "<dateHeure>2018-01-19 13:08:48</dateHeure><rythmeCardiaque>81</rythmeCardiaque></point>"
				+ "<point><idPoint>2</idPoint><latitude>48.2159</latitude><longitude>-1.5485</longitude><altitude>110</altitude>"
				+ "<dateHeure>2018-01-19 13:11:48</dateHeure><rythmeCardiaque>86</rythmeCardiaque></point>");
		
		Trace laTrace = new Trace();
		String msg = PasserelleServicesWebXMLCorentin.getUnParcoursEtSesPoints("europa", Outils.sha1("mdputilisateurrrrrr"), 2, laTrace);
		assertEquals("Erreur : authentification incorrecte.", msg);
		assertEquals(0, laTrace.getNombrePoints());
		
		msg = PasserelleServicesWebXMLCorentin.getUnParcoursEtSesPoints("europa", Outils.sha1("mdputilisateur"), 2, laTrace);
		assertEquals("Données de la trace demandée.", msg);
		assertEquals(2, laTrace.getId());
		assertEquals("2018-01-19 13:08:48", Outils.formaterDateHeureUS(laTrace.getDateHeureDebut()));
		assertEquals(true, laTrace.getTerminee());
		assertEquals("2018-01-19 13:11:48", Outils.formaterDateHeureUS(laTrace.getDateHeureFin()));
		assertEquals(2, laTrace.getIdUtilisateur());
		assertEquals(2, laTrace.getNombrePoints());
		PointDeTrace lePoint = laTrace.getLesPointsDeTrace().get(1);
		assertEquals(2, lePoint.getIdTrace());
		assertEquals(2, lePoint.getId());
		assertEquals(48.2159, lePoint.getLatitude(), 0.000001);
		assertEquals(-1.5485, lePoint.getLongitude(), 0.000001);
		assertEquals(110, lePoint.getAltitude(), 0.000001);
		assertEquals("2018-01-19 13:11:48", Outils.formaterDateHeureUS(lePoint.getDateHeure()));
		assertEquals(86, lePoint.getRythmeCardio());
	}
	
	// paramètres propres à un appel + paramètres communs à plusieurs appels
	private static String[] avec(String[] communs, String... autres) {
		String[] tous = new String[communs.length + autres.length];
		System.arraycopy(autres, 0, tous, 0, autres.length);
		System.arraycopy(communs, 0, tous, autres.length, communs.length);
		return tous;
	}
	
} // fin du test
