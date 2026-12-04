// Projet tracelink - passerelle Java vers l'API TraceGPS
// Fichier : FausseApiTraceGPS.java
// Fausse API TraceGPS pour les tests unitaires : un petit serveur HTTP local qui renvoie des réponses XML
// préparées à l'avance, ce qui permet de tester les passerelles sans serveur PHP ni base de données

package tracelink.testsunitaires;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

// Exemple d'utilisation dans un test :
//
//    api.quand("Connecter", "pseudo=admin", "mdpSha1=" + Outils.sha1("mdpadmin")).repond("Administrateur authentifié.");
//    assertEquals("Administrateur authentifié.", PasserelleServicesWebXML.connecter("admin", Outils.sha1("mdpadmin")));
//
// Une réponse n'est renvoyée que si le service appelé ET tous les paramètres indiqués correspondent à la requête :
// le test vérifie donc aussi que la passerelle construit correctement l'URL du service web.
// Si aucune règle ne correspond, la fausse API renvoie un message qui décrit la requête reçue,
// pour que l'échec du test indique ce que la passerelle a réellement envoyé.

public class FausseApiTraceGPS {

	// préfixe des URL des services web (équivalent de ".../tracegps/api/")
	private static final String CHEMIN_API = "/api/";

	private final HttpServer _serveur;
	private final List<Regle> _lesRegles = new ArrayList<Regle>();

	// Démarre la fausse API sur un port libre de la machine locale
	public FausseApiTraceGPS() throws IOException {
		_serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		_serveur.createContext(CHEMIN_API, new HttpHandler() {
			@Override
			public void handle(HttpExchange lEchange) throws IOException {
				traiterRequete(lEchange);
			}
		});
		_serveur.start();
	}

	// Adresse à donner aux passerelles (setAdresseHebergeur)
	public String getAdresse() {
		return "http://127.0.0.1:" + _serveur.getAddress().getPort() + CHEMIN_API;
	}

	// Arrête le serveur
	public void arreter() {
		_serveur.stop(0);
	}

	// Oublie toutes les réponses préparées (à appeler avant chaque test)
	public synchronized void reinitialiser() {
		_lesRegles.clear();
	}

	// Prépare une réponse pour un service et des paramètres donnés (sous la forme "cle=valeur")
	public synchronized Regle quand(String nomService, String... parametres) {
		Regle laRegle = new Regle(nomService, parametres);
		_lesRegles.add(laRegle);
		return laRegle;
	}

	// Une réponse préparée : service + paramètres attendus -> contenu XML renvoyé
	public static class Regle {
		private final String _nomService;
		private final Map<String, String> _lesParametres = new HashMap<String, String>();
		private String _reponse = null;
		private String _donneesXml = "";

		private Regle(String nomService, String[] parametres) {
			_nomService = nomService;
			for (String unParametre : parametres) {
				String[] cleValeur = unParametre.split("=", 2);
				_lesParametres.put(cleValeur[0], cleValeur.length > 1 ? cleValeur[1] : "");
			}
		}

		// Texte de la balise <reponse>
		public void repond(String laReponse) {
			repond(laReponse, "");
		}

		// Texte de la balise <reponse> et contenu XML de la balise <donnees> (déjà formaté)
		public void repond(String laReponse, String donneesXml) {
			_reponse = laReponse;
			_donneesXml = donneesXml;
		}

		private boolean correspond(String nomService, Map<String, String> parametresRecus) {
			if (_reponse == null || ! _nomService.equals(nomService)) return false;
			for (Map.Entry<String, String> unParametre : _lesParametres.entrySet()) {
				if (! unParametre.getValue().equals(parametresRecus.get(unParametre.getKey()))) return false;
			}
			return true;
		}
	}

	// ------------------------------------------------------------------------------------------------

	private void traiterRequete(HttpExchange lEchange) throws IOException {
		String nomService = lEchange.getRequestURI().getPath().substring(CHEMIN_API.length());
		String laRequete = lEchange.getRequestURI().getRawQuery();
		Map<String, String> lesParametres = decoderParametres(laRequete);

		String laReponse = null;
		String lesDonnees = "";
		synchronized (this) {
			for (Regle uneRegle : _lesRegles) {
				if (uneRegle.correspond(nomService, lesParametres)) {
					laReponse = uneRegle._reponse;
					lesDonnees = uneRegle._donneesXml;
					break;
				}
			}
		}
		if (laReponse == null) {
			laReponse = "Fausse API : aucune réponse prévue pour " + nomService + " avec " + lesParametres;
		}

		String leXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
				+ "<data><reponse>" + echapperXml(laReponse) + "</reponse>"
				+ "<donnees>" + lesDonnees + "</donnees></data>";
		byte[] lesOctets = leXml.getBytes("UTF-8");

		lEchange.getResponseHeaders().set("Content-Type", "text/xml; charset=utf-8");
		lEchange.sendResponseHeaders(200, lesOctets.length);
		OutputStream leFlux = lEchange.getResponseBody();
		leFlux.write(lesOctets);
		leFlux.close();
	}

	private static Map<String, String> decoderParametres(String laRequete) throws UnsupportedEncodingException {
		Map<String, String> lesParametres = new HashMap<String, String>();
		if (laRequete == null || laRequete.isEmpty()) return lesParametres;
		for (String unMorceau : laRequete.split("&")) {
			String[] cleValeur = unMorceau.split("=", 2);
			String laCle = URLDecoder.decode(cleValeur[0], "UTF-8");
			String laValeur = cleValeur.length > 1 ? URLDecoder.decode(cleValeur[1], "UTF-8") : "";
			lesParametres.put(laCle, laValeur);
		}
		return lesParametres;
	}

	private static String echapperXml(String leTexte) {
		return leTexte.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
