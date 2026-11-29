// Projet tracelink - passerelle Java vers l'API TraceGPS
// Fichier : TestPasserelleFichierXML.java
// Test visuel des passerelles vers les fichiers GPX, TCX et PWX (affichage console)

package tracelink.testsvisuels;

import tracelink.classes.PasserelleFichierXML;
import tracelink.classes.PasserelleGPX;
import tracelink.classes.PasserellePWX;
import tracelink.classes.PasserelleTCX;
import tracelink.classes.Trace;

public class TestPasserelleFichierXML {

	public static void main(String[] args) {
        // test des passerelles
        // les fichiers de données sont placés dans le dossier d'exécution
        String nomFichier = "";

        nomFichier = "fit-20161203T102115.gpx";
        //nomFichier = "fit-20161203T102115.pwx";
        //nomFichier = "fit-20161203T102115.tcx";

        Trace laTrace = new Trace();
        PasserelleFichierXML laPasserelle = null;

        // création de la passerelle en fonction du type de fichier
        if (nomFichier.toLowerCase().endsWith(".gpx")) laPasserelle = new PasserelleGPX();
        if (nomFichier.toLowerCase().endsWith(".pwx")) laPasserelle = new PasserellePWX();
        if (nomFichier.toLowerCase().endsWith(".tcx")) laPasserelle = new PasserelleTCX();

        String msg = laPasserelle.getUneTrace(nomFichier, laTrace);
		
		if ( msg.equals("") )
			System.out.println(laTrace.toString());		// si aucune erreur
		else
			System.out.println(msg);					// si erreur retournée par la passerelle
	}
}
