package AnnotatedSentence;

import FrameNet.FrameNet;
import FrameNet.DisplayedFrame;
import javafx.util.Pair;
import org.junit.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;

public class DataSetControlTest {

    private HashMap<String, ArrayList<AnnotatedPhrase>> constructDependencies(AnnotatedCorpus corpus){
        HashMap<String, ArrayList<AnnotatedPhrase>> result = new HashMap<>();
        for (int i = 0; i < corpus.sentenceCount(); i++){
            AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(i);
            int rootWordIndex = -1;
            for (int j = 0; j < sentence.wordCount(); j++){
                AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                if (word.getUniversalDependency() != null && word.getUniversalDependency().toString().equalsIgnoreCase("root")){
                    rootWordIndex = j;
                    break;
                }
            }
            if (rootWordIndex != -1){
                ArrayList<AnnotatedPhrase> groups = sentence.getDependencyGroups(rootWordIndex + 1);
                result.put(sentence.getFileName(), groups);
            }
        }
        return result;
    }

    private HashMap<String, ArrayList<AnnotatedPhrase>> constructFrameElements(AnnotatedCorpus corpus){
        HashMap<String, ArrayList<AnnotatedPhrase>> result = new HashMap<>();
        for (int i = 0; i < corpus.sentenceCount(); i++){
            AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(i);
            String predicateId = null;
            for (int j = 0; j < sentence.wordCount(); j++){
                AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                if (word.getUniversalDependency() != null && word.getUniversalDependency().toString().equalsIgnoreCase("root")){
                    predicateId = word.getSemantic();
                    break;
                }
            }
            if (predicateId != null){
                ArrayList<AnnotatedPhrase> groups = sentence.getFrameElementGroups(predicateId);
                if (!groups.isEmpty()){
                    result.put(sentence.getFileName(), groups);
                }
            }
        }
        return result;
    }

    private HashMap<String, ArrayList<AnnotatedPhrase>> constructPropbankArguments(AnnotatedCorpus corpus){
        HashMap<String, ArrayList<AnnotatedPhrase>> result = new HashMap<>();
        for (int i = 0; i < corpus.sentenceCount(); i++){
            AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(i);
            String predicateId = null;
            for (int j = 0; j < sentence.wordCount(); j++){
                AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                if (word.getUniversalDependency() != null && word.getUniversalDependency().toString().equalsIgnoreCase("root")){
                    predicateId = word.getSemantic();
                    break;
                }
            }
            if (predicateId != null){
                ArrayList<AnnotatedPhrase> groups = sentence.getArgumentGroups(predicateId);
                if (!groups.isEmpty()){
                    result.put(sentence.getFileName(), groups);
                }
            }
        }
        return result;
    }

    private String removePunctuation(String sentence){
        return sentence.replace(" ; ", " ").replace(" , ", " ").replace(" : ", " ").replace(" ;", "").replace(" ,", "").replace(" :", "").replace("; ", "").replace(", ", "").replace(": ", "");
    }

    private HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> matchGroups(String matchType, String prefix, HashMap<String, ArrayList<AnnotatedPhrase>> dependencyGroups, HashMap<String, ArrayList<AnnotatedPhrase>> srlgroups){
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result = new HashMap<>();
        for (String file : srlgroups.keySet()){
            ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups = new ArrayList<>();
            ArrayList<AnnotatedPhrase> srlPhrases = srlgroups.get(file);
            ArrayList<AnnotatedPhrase> dependencyPhrases = dependencyGroups.get(file);
            boolean allFound = true;
            for (AnnotatedPhrase srlPhrase : srlPhrases){
                boolean found = false;
                for (AnnotatedPhrase dependencyPhrase : dependencyPhrases){
                    if (srlPhrase.toWords().equals(dependencyPhrase.toWords())){
                        groups.add(new Pair<>(srlPhrase, dependencyPhrase));
                        found = true;
                        break;
                    }
                }
                if (!found){
                    for (AnnotatedPhrase dependencyPhrase : dependencyPhrases){
                        if (removePunctuation(srlPhrase.toWords()).equals(removePunctuation(dependencyPhrase.toWords()))){
                            groups.add(new Pair<>(srlPhrase, dependencyPhrase));
                            found = true;
                            break;
                        }
                    }
                    if (!found){
                        for (AnnotatedPhrase dependencyPhrase : dependencyPhrases){
                            if (dependencyPhrase.toWords().startsWith(srlPhrase.toWords()) && dependencyPhrase.wordCount() == srlPhrase.wordCount() + 1 && ((AnnotatedWord) dependencyPhrase.getWord(dependencyPhrase.wordCount() - 1)).getUniversalDependency().toString().equalsIgnoreCase("COMPOUND")){
                                groups.add(new Pair<>(srlPhrase, dependencyPhrase));
                                found = true;
                                break;
                            }
                        }
                        if (!found){
                            allFound = false;
                            if (!matchType.isEmpty()){
                                System.out.println(matchType + " Not found: " + prefix + file + " Phrase: " + srlPhrase.toWords());
                            }
                        }
                    }
                }
            }
            if (!groups.isEmpty()){
                result.put(prefix + file, groups);
            }
            if (allFound && !matchType.isEmpty()){
                System.out.println(matchType + " Clean: " + prefix + file);
            }
        }
        return result;
    }

    private HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> matchGroupsSimple(String prefix, HashMap<String, ArrayList<AnnotatedPhrase>> srlGroups1, HashMap<String, ArrayList<AnnotatedPhrase>> srlGroups2){
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result = new HashMap<>();
        for (String file : srlGroups1.keySet()){
            ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups = new ArrayList<>();
            ArrayList<AnnotatedPhrase> srlPhrases1 = srlGroups1.get(file);
            if (srlGroups2.containsKey(file)){
                ArrayList<AnnotatedPhrase> srlPhrases2 = srlGroups2.get(file);
                for (AnnotatedPhrase srlPhrase1 : srlPhrases1){
                    for (AnnotatedPhrase srlPhrase2 : srlPhrases2){
                        if (srlPhrase1.toWords().equals(srlPhrase2.toWords())){
                            groups.add(new Pair<>(srlPhrase1, srlPhrase2));
                            break;
                        }
                        if (removePunctuation(srlPhrase1.toWords()).equals(removePunctuation(srlPhrase2.toWords()))){
                            groups.add(new Pair<>(srlPhrase1, srlPhrase2));
                            break;
                        }
                    }
                }
            }
            if (!groups.isEmpty()){
                result.put(prefix + file, groups);
            }
        }
        return result;
    }

    private void printOutput(String dataSet, boolean frameNetCheck, HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result) throws FileNotFoundException {
        PrintWriter output;
        if (frameNetCheck){
            output = new PrintWriter(dataSet + "-matched-groups-framenet.txt");
        } else {
            output = new PrintWriter(dataSet + "-matched-groups-propbank.txt");
        }
        for (String key : result.keySet()){
            for (Pair<AnnotatedPhrase, AnnotatedPhrase> pair : result.get(key)){
                output.println(key + "\t" + pair.getKey().getTag() + "\t" + pair.getKey().toWords() + "\t" + pair.getValue().toWords());
            }
        }
        output.close();
    }

    private void testSingleFolder(String dataSet, String fileName, boolean frameNetCheck) throws FileNotFoundException {
        AnnotatedCorpus corpus;
        HashMap<String, ArrayList<AnnotatedPhrase>> dependencyGroups, srlGroups;
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result;
        corpus = new AnnotatedCorpus(new File(fileName));
        dependencyGroups = constructDependencies(corpus);
        if (frameNetCheck){
            srlGroups = constructFrameElements(corpus);
        } else {
            srlGroups = constructPropbankArguments(corpus);
        }
        if (frameNetCheck){
            result = new HashMap<>(matchGroups("FRAMENET", "", dependencyGroups, srlGroups));
        } else {
            result = new HashMap<>(matchGroups("PROPBANK", "", dependencyGroups, srlGroups));
        }
        printOutput(dataSet, frameNetCheck, result);
    }

    private void testMultipleFolder(boolean frameNetCheck) throws FileNotFoundException {
        AnnotatedCorpus corpus;
        HashMap<String, ArrayList<AnnotatedPhrase>> dependencyGroups, srlGroups;
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result = new HashMap<>();
        PrintWriter output;
        File[] listOfFiles = new File("../../FrameNet-Examples/Turkish-Phrase/").listFiles();
        for (File file:listOfFiles) {
            if (file.isDirectory()) {
                String fileName = file.getName();
                corpus = new AnnotatedCorpus(new File("../../FrameNet-Examples/Turkish-Phrase/" + fileName));
                dependencyGroups = constructDependencies(corpus);
                if (frameNetCheck){
                    srlGroups = constructFrameElements(corpus);
                } else {
                    srlGroups = constructPropbankArguments(corpus);
                }
                result.putAll(matchGroups("FRAMENET", fileName + "/", dependencyGroups, srlGroups));
            }
        }
        printOutput("FRAMENET", frameNetCheck, result);
    }

    @Test
    public void testFrameNetCheck() throws FileNotFoundException {
        testSingleFolder("ATIS", "../../Atis/Turkish-Phrase/", true);
        testSingleFolder("TOURISM", "../../Etstur/Turkish-Phrase/", true);
        testSingleFolder("KENET", "../../Kenet-Examples/Turkish-Phrase/", true);
        testSingleFolder("PENN15", "../../Penn-Treebank/Turkish-Phrase/", true);
        testSingleFolder("PENN20","../../Penn-Treebank-20/Turkish-Phrase/", true);
        testMultipleFolder(true);
    }

    @Test
    public void testPropBankCheck() throws FileNotFoundException {
        testSingleFolder("ATIS", "../../Atis/Turkish-Phrase/", false);
        testSingleFolder("TOURISM", "../../Etstur/Turkish-Phrase/", false);
        testSingleFolder("KENET", "../../Kenet-Examples/Turkish-Phrase/", false);
        testSingleFolder("PENN15", "../../Penn-Treebank/Turkish-Phrase/", false);
        testSingleFolder("PENN20","../../Penn-Treebank-20/Turkish-Phrase/", false);
        testMultipleFolder(false);
    }

    private void compareSingleFolderBasedOnDependency(String dataset, String fileName) {
        AnnotatedCorpus corpus;
        HashMap<String, ArrayList<AnnotatedPhrase>> dependencyGroups, srlGroups1, srlGroups2;
        corpus = new AnnotatedCorpus(new File(fileName));
        dependencyGroups = constructDependencies(corpus);
        srlGroups1 = constructFrameElements(corpus);
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result1 = matchGroups("", "", dependencyGroups, srlGroups1);
        srlGroups2 = constructPropbankArguments(corpus);
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result2 = matchGroups("", "", dependencyGroups, srlGroups2);
        for (String file : result1.keySet()) {
            if (result2.containsKey(file)){
                ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups1 = result1.get(file);
                ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups2 = result2.get(file);
                for (Pair<AnnotatedPhrase, AnnotatedPhrase> group1 : groups1) {
                    for (Pair<AnnotatedPhrase, AnnotatedPhrase> group2 : groups2) {
                        if (group1.getValue().equals(group2.getValue())) {
                            System.out.println(group1.getKey().getTag() + "->" + group2.getKey().getTag() + "$" + dataset + "/" + file);
                            break;
                        }
                    }
                }
            }
        }
    }

    private void compareMultipleFolderBasedOnDependency() {
        AnnotatedCorpus corpus;
        HashMap<String, ArrayList<AnnotatedPhrase>> dependencyGroups, srlGroups1, srlGroups2;
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result = new HashMap<>();
        File[] listOfFiles = new File("../../FrameNet-Examples/Turkish-Phrase/").listFiles();
        for (File file:listOfFiles) {
            if (file.isDirectory()) {
                String fileName = file.getName();
                corpus = new AnnotatedCorpus(new File("../../FrameNet-Examples/Turkish-Phrase/" + fileName));
                dependencyGroups = constructDependencies(corpus);
                srlGroups1 = constructFrameElements(corpus);
                HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result1 = matchGroups("", fileName + "/", dependencyGroups, srlGroups1);
                srlGroups2 = constructPropbankArguments(corpus);
                HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result2 = matchGroups("", fileName + "/", dependencyGroups, srlGroups2);
                for (String file2 : result1.keySet()) {
                    if (result2.containsKey(file2)){
                        ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups1 = result1.get(file2);
                        ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups2 = result2.get(file2);
                        for (Pair<AnnotatedPhrase, AnnotatedPhrase> group1 : groups1) {
                            for (Pair<AnnotatedPhrase, AnnotatedPhrase> group2 : groups2) {
                                if (group1.getValue().equals(group2.getValue())) {
                                    System.out.println(group1.getKey().getTag() + "->" + group2.getKey().getTag() + "$" + file2);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void compareSingleFolder(String dataset, String fileName) {
        AnnotatedCorpus corpus;
        HashMap<String, ArrayList<AnnotatedPhrase>> srlGroups1, srlGroups2;
        corpus = new AnnotatedCorpus(new File(fileName));
        srlGroups1 = constructFrameElements(corpus);
        srlGroups2 = constructPropbankArguments(corpus);
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result = matchGroupsSimple("", srlGroups1, srlGroups2);
        for (String file : result.keySet()) {
            ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups = result.get(file);
            for (Pair<AnnotatedPhrase, AnnotatedPhrase> group : groups) {
                System.out.println(group.getKey().getTag() + "->" + group.getValue().getTag() + "$" + dataset + "/" + file);
            }
        }
    }

    private void compareMultipleFolder() {
        AnnotatedCorpus corpus;
        HashMap<String, ArrayList<AnnotatedPhrase>> srlGroups1, srlGroups2;
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result = new HashMap<>();
        File[] listOfFiles = new File("../../FrameNet-Examples/Turkish-Phrase/").listFiles();
        for (File file:listOfFiles) {
            if (file.isDirectory()) {
                String fileName = file.getName();
                corpus = new AnnotatedCorpus(new File("../../FrameNet-Examples/Turkish-Phrase/" + fileName));
                srlGroups1 = constructFrameElements(corpus);
                srlGroups2 = constructPropbankArguments(corpus);
                result = matchGroupsSimple(fileName + "/", srlGroups1, srlGroups2);
                for (String file2 : result.keySet()) {
                    ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups = result.get(file2);
                    for (Pair<AnnotatedPhrase, AnnotatedPhrase> group : groups) {
                        System.out.println(group.getKey().getTag() + "->" + group.getValue().getTag() + "$" + file2);
                    }
                }
            }
        }
    }

    private void findCandidatesSingleFolder(String dataset, String fileName) {
        AnnotatedCorpus corpus;
        HashMap<String, ArrayList<AnnotatedPhrase>> dependencyGroups, srlGroups1, srlGroups2;
        corpus = new AnnotatedCorpus(new File(fileName));
        dependencyGroups = constructDependencies(corpus);
        srlGroups2 = constructFrameElements(corpus);
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result2 = matchGroups("", "", dependencyGroups, srlGroups2);
        srlGroups1 = constructPropbankArguments(corpus);
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result1 = matchGroups("", "", dependencyGroups, srlGroups1);
        for (String file : result1.keySet()) {
            if (result2.containsKey(file)){
                ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups1 = result1.get(file);
                ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups2 = result2.get(file);
                for (Pair<AnnotatedPhrase, AnnotatedPhrase> group1 : groups1) {
                    boolean found = false;
                    for (Pair<AnnotatedPhrase, AnnotatedPhrase> group2 : groups2) {
                        if (group1.getValue().equals(group2.getValue())) {
                            found = true;
                            break;
                        }
                    }
                    if (!found){
                        System.out.println(dataset + "/" + file + "$" + group1.getKey().toWords());
                    }
                }
            }
        }
    }

    private void findCandidatesMultipleFolder() {
        AnnotatedCorpus corpus;
        HashMap<String, ArrayList<AnnotatedPhrase>> dependencyGroups, srlGroups1, srlGroups2;
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result = new HashMap<>();
        File[] listOfFiles = new File("../../FrameNet-Examples/Turkish-Phrase/").listFiles();
        for (File file:listOfFiles) {
            if (file.isDirectory()) {
                String fileName = file.getName();
                corpus = new AnnotatedCorpus(new File("../../FrameNet-Examples/Turkish-Phrase/" + fileName));
                dependencyGroups = constructDependencies(corpus);
                srlGroups2 = constructFrameElements(corpus);
                HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result2 = matchGroups("", fileName + "/", dependencyGroups, srlGroups2);
                srlGroups1 = constructPropbankArguments(corpus);
                HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result1 = matchGroups("", fileName + "/", dependencyGroups, srlGroups1);
                for (String file2 : result1.keySet()) {
                    if (result2.containsKey(file2)){
                        ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups1 = result1.get(file2);
                        ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>> groups2 = result2.get(file2);
                        for (Pair<AnnotatedPhrase, AnnotatedPhrase> group1 : groups1) {
                            boolean found = false;
                            for (Pair<AnnotatedPhrase, AnnotatedPhrase> group2 : groups2) {
                                if (group1.getValue().equals(group2.getValue())) {
                                    found = true;
                                    break;
                                }
                            }
                            if (!found){
                                System.out.println(file2 + "$" + group1.getKey().toWords());
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    public void comparePropBankWithFramenet() {
        compareSingleFolder("Atis", "../../Atis/Turkish-Phrase/");
        compareSingleFolder("Etstur" , "../../Etstur/Turkish-Phrase/");
        compareSingleFolder("Kenet", "../../Kenet-Examples/Turkish-Phrase/");
        compareSingleFolder("Penn15", "../../Penn-Treebank/Turkish-Phrase/");
        compareSingleFolder("Penn20", "../../Penn-Treebank-20/Turkish-Phrase/");
        compareMultipleFolder();
    }

    @Test
    public void comparePropBankWithFramenetBasedOnDependency() {
        compareSingleFolderBasedOnDependency("Atis", "../../Atis/Turkish-Phrase/");
        compareSingleFolderBasedOnDependency("Etstur" , "../../Etstur/Turkish-Phrase/");
        compareSingleFolderBasedOnDependency("Kenet", "../../Kenet-Examples/Turkish-Phrase/");
        compareSingleFolderBasedOnDependency("Penn15", "../../Penn-Treebank/Turkish-Phrase/");
        compareSingleFolderBasedOnDependency("Penn20", "../../Penn-Treebank-20/Turkish-Phrase/");
        compareMultipleFolderBasedOnDependency();
    }

    @Test
    public void findCandidates() {
        findCandidatesSingleFolder("Atis", "../../Atis/Turkish-Phrase/");
        findCandidatesSingleFolder("Etstur" , "../../Etstur/Turkish-Phrase/");
        findCandidatesSingleFolder("Kenet", "../../Kenet-Examples/Turkish-Phrase/");
        findCandidatesSingleFolder("Penn15", "../../Penn-Treebank/Turkish-Phrase/");
        findCandidatesSingleFolder("Penn20", "../../Penn-Treebank-20/Turkish-Phrase/");
        findCandidatesMultipleFolder();
    }

    private void constructFrameGroups(String dataset, String fileName) throws FileNotFoundException, UnsupportedEncodingException {
        AnnotatedCorpus corpus = new AnnotatedCorpus(new File(fileName));
        HashMap<String, ArrayList<String>> frameGroups = new HashMap<>();
        FrameNet frameNet = new FrameNet();
        for (int j = 0; j < corpus.sentenceCount(); j++){
            AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(j);
            ArrayList<DisplayedFrame> frames = sentence.getFrames(frameNet);
            for (DisplayedFrame frame : frames){
                String frameName = frame.getFrame().getName();
                if (!frameGroups.containsKey(frameName)){
                    frameGroups.put(frameName, new ArrayList<>());
                }
                if (!frameGroups.get(frameName).contains(sentence.getFileName())){
                    frameGroups.get(frameName).add(sentence.getFileName());
                }
            }
        }
        for (String frameName : frameGroups.keySet()){
            if (frameGroups.get(frameName).size() >= 20){
                PrintWriter output = new PrintWriter(new File(dataset + "-" + frameName + ".txt"), "UTF-8");
                for (String fileName2 : frameGroups.get(frameName)){
                    output.println(fileName2);
                }
                output.close();
            }
        }
    }

    @Test
    public void testFrameGroups() throws FileNotFoundException, UnsupportedEncodingException {
        constructFrameGroups("Kenet", "../../Kenet-Examples/Turkish-Phrase/");
        constructFrameGroups("Penn15", "../../Penn-Treebank/Turkish-Phrase/");
        constructFrameGroups("Penn20", "../../Penn-Treebank-20/Turkish-Phrase/");
    }

}
