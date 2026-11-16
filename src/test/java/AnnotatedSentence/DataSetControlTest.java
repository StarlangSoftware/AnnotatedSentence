package AnnotatedSentence;

import javafx.util.Pair;
import org.junit.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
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
                            System.out.println(matchType + " Not found: " + prefix + file + " Phrase: " + srlPhrase.toWords());
                        }
                    }
                }
            }
            if (!groups.isEmpty()){
                result.put(prefix + file, groups);
            }
            if (allFound){
                System.out.println(matchType + " Clean: " + prefix + file);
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
        corpus = new AnnotatedCorpus(new File(fileName));
        dependencyGroups = constructDependencies(corpus);
        if (frameNetCheck){
            srlGroups = constructFrameElements(corpus);
        } else {
            srlGroups = constructPropbankArguments(corpus);
        }
        HashMap<String, ArrayList<Pair<AnnotatedPhrase, AnnotatedPhrase>>> result = new HashMap<>(matchGroups(dataSet, "", dependencyGroups, srlGroups));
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

}
