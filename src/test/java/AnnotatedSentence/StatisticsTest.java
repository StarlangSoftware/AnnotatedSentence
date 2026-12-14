package AnnotatedSentence;

import Dictionary.Pos;
import WordNet.*;
import org.junit.Test;

import java.io.File;
import java.util.HashSet;
import java.util.Map;

public class StatisticsTest {

    public void verbsMultiFolder(){
        WordNet turkish = new WordNet();
        String dataset = "FrameNet-Examples";
        File[] listOfFiles = new File("../../FrameNet-Examples/Turkish-Phrase/").listFiles();
        for (File file:listOfFiles) {
            if (file.isDirectory()){
                String fileName = file.getName();
                AnnotatedCorpus corpus = new AnnotatedCorpus(new File("../../" + dataset + "/Turkish-Phrase/" + fileName));
                for (int i = 0; i < corpus.sentenceCount(); i++){
                    AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(i);
                    HashSet<String> verbs = new HashSet<>();
                    for (int j = 0; j < sentence.wordCount(); j++){
                        AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                        if (word.getSemantic() != null){
                            SynSet synSet = turkish.getSynSetWithId(word.getSemantic());
                            if (synSet != null && synSet.getPos().equals(Pos.VERB)){
                                verbs.add(word.getSemantic());
                            }
                        }
                    }
                    for (String id: verbs){
                        System.out.print(id + "\t" + turkish.getSynSetWithId(id).getDefinition() + "\t" + dataset + "-" + fileName + "\t" + sentence.getFileName() + "\t" +  sentence.toWords() + "\t");
                        for (int j = 0; j < sentence.wordCount(); j++){
                            AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                            if (word.getSemantic() != null && word.getSemantic().equals(id)){
                                System.out.print(" " + word.getName());
                            }
                        }
                        System.out.println();
                    }
                }
            }
        }
    }

    public void verbs(){
        WordNet turkish = new WordNet();
        String dataset = "Penn-Treebank-20";
        AnnotatedCorpus corpus = new AnnotatedCorpus(new File("../../" + dataset + "/Turkish-Phrase/"));
        for (int i = 0; i < corpus.sentenceCount(); i++){
            AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(i);
            HashSet<String> verbs = new HashSet<>();
            for (int j = 0; j < sentence.wordCount(); j++){
                AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                if (word.getSemantic() != null){
                    SynSet synSet = turkish.getSynSetWithId(word.getSemantic());
                    if (synSet != null && synSet.getPos().equals(Pos.VERB)){
                        verbs.add(word.getSemantic());
                    }
                }
            }
            for (String id: verbs){
                System.out.print(id + "\t" + turkish.getSynSetWithId(id).getDefinition() + "\t" + dataset + "\t" + sentence.getFileName() + "\t" +  sentence.toWords() + "\t");
                for (int j = 0; j < sentence.wordCount(); j++){
                    AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                    if (word.getSemantic() != null && word.getSemantic().equals(id)){
                        System.out.print(" " + word.getName());
                    }
                }
                System.out.println();
            }
        }
    }

    public void statistics(){
        AnnotatedCorpus corpus = new AnnotatedCorpus(new File("../../Penn-Treebank-20/Turkish-Phrase/"));
        System.out.println("Unique Surface Forms");
        System.out.println(corpus.uniqueSurfaceForms());
        System.out.println("Token Count Except Punctuations");
        System.out.println(corpus.tokenCountExceptPunctuations());
        System.out.println("Top Dependency Annotations");
        for (Map.Entry<String, Integer> entry : corpus.topDependencyAnnotations()){
            System.out.println(entry.getKey() + "->" + entry.getValue());
        }
        System.out.println("Top 20 Surface Forms");
        for (Map.Entry<String, Integer> entry : corpus.topSurfaceForms(20)){
            System.out.println(entry.getKey() + "->" + entry.getValue());
        }
        System.out.println("Top 20 Root Forms");
        for (Map.Entry<String, Integer> entry : corpus.topRootForms(20)){
            System.out.println(entry.getKey() + "->" + entry.getValue());
        }
        System.out.println("Root Pos Tags");
        for (Map.Entry<String, Integer> entry : corpus.rootPosTags()){
            System.out.println(entry.getKey() + "->" + entry.getValue());
        }
    }

    private void frameNetStatisticsSingleFolder(String folder){
        AnnotatedCorpus corpus = new AnnotatedCorpus(new File(folder));
        int numberOfSentences = 0, numberOfFrameElements = 0, numberOfPredicates = 0;
        for (int i = 0; i < corpus.sentenceCount(); i++){
            AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(i);
            boolean found = false;
            for (int j = 0; j < sentence.wordCount(); j++){
                AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                if (word.getFrameElementList() != null){
                    for (String frameElement : word.getFrameElementList().getFrameElements()){
                        if (!frameElement.contains("PREDICATE") && !frameElement.contains("NONE")){
                            numberOfFrameElements++;
                            found = true;
                        }
                        if (frameElement.contains("PREDICATE")){
                            numberOfPredicates++;
                        }
                    }
                }
            }
            if (found){
                numberOfSentences++;
            }
        }
        System.out.println("Sentences: " + numberOfSentences);
        System.out.println("Frame Elements: " + numberOfFrameElements);
        System.out.println("Predicates: " + numberOfPredicates);
    }

    private void frameNetStatisticsMultipleFolder(){
        int numberOfSentences = 0, numberOfFrameElements = 0, numberOfPredicates = 0;
        File[] listOfFiles = new File("../../FrameNet-Examples/Turkish-Phrase/").listFiles();
        for (File file:listOfFiles) {
            if (file.isDirectory()) {
                String fileName = file.getName();
                AnnotatedCorpus corpus = new AnnotatedCorpus(new File("../../FrameNet-Examples/Turkish-Phrase/" + fileName));
                for (int i = 0; i < corpus.sentenceCount(); i++){
                    AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(i);
                    boolean found = false;
                    for (int j = 0; j < sentence.wordCount(); j++){
                        AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                        if (word.getFrameElementList() != null){
                            for (String frameElement : word.getFrameElementList().getFrameElements()){
                                if (!frameElement.contains("PREDICATE") && !frameElement.contains("NONE")){
                                    numberOfFrameElements++;
                                    found = true;
                                }
                                if (frameElement.contains("PREDICATE")){
                                    numberOfPredicates++;
                                }
                            }
                        }
                    }
                    if (found){
                        numberOfSentences++;
                    }
                }
            }
        }
        System.out.println("Sentences: " + numberOfSentences);
        System.out.println("Frame Elements: " + numberOfFrameElements);
        System.out.println("Predicates: " + numberOfPredicates);
    }

    @Test
    public void frameNetStatistics(){
        System.out.println("ATIS");
        frameNetStatisticsSingleFolder("../../Atis/Turkish-Phrase/");
        System.out.println("TOURISM");
        frameNetStatisticsSingleFolder("../../Etstur/Turkish-Phrase/");
        System.out.println("PENN15");
        frameNetStatisticsSingleFolder("../../Penn-Treebank/Turkish-Phrase/");
        System.out.println("PENN20");
        frameNetStatisticsSingleFolder("../../Penn-Treebank-20/Turkish-Phrase/");
        System.out.println("KENET");
        frameNetStatisticsSingleFolder("../../Kenet-Examples/Turkish-Phrase/");
        System.out.println("FRAMENET");
        frameNetStatisticsMultipleFolder();
    }

    private void propBankStatisticsSingleFolder(String folder){
        AnnotatedCorpus corpus = new AnnotatedCorpus(new File(folder));
        int numberOfSentences = 0, numerOfArguments = 0, numberOfPredicates = 0;
        for (int i = 0; i < corpus.sentenceCount(); i++){
            AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(i);
            boolean found = false;
            for (int j = 0; j < sentence.wordCount(); j++){
                AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                if (word.getArgumentList() != null){
                    for (String frameElement : word.getArgumentList().getArguments()){
                        if (!frameElement.contains("PREDICATE") && !frameElement.contains("NONE")){
                            numerOfArguments++;
                            found = true;
                        }
                        if (frameElement.contains("PREDICATE")){
                            numberOfPredicates++;
                        }
                    }
                }
            }
            if (found){
                numberOfSentences++;
            }
        }
        System.out.println("Sentences: " + numberOfSentences);
        System.out.println("Arguments: " + numerOfArguments);
        System.out.println("Predicates: " + numberOfPredicates);
    }

    private void propBankStatisticsMultipleFolder(){
        int numberOfSentences = 0, numberOfArguments = 0, numberOfPredicates = 0;
        File[] listOfFiles = new File("../../FrameNet-Examples/Turkish-Phrase/").listFiles();
        for (File file:listOfFiles) {
            if (file.isDirectory()) {
                String fileName = file.getName();
                AnnotatedCorpus corpus = new AnnotatedCorpus(new File("../../FrameNet-Examples/Turkish-Phrase/" + fileName));
                for (int i = 0; i < corpus.sentenceCount(); i++){
                    AnnotatedSentence sentence = (AnnotatedSentence) corpus.getSentence(i);
                    boolean found = false;
                    for (int j = 0; j < sentence.wordCount(); j++){
                        AnnotatedWord word = (AnnotatedWord) sentence.getWord(j);
                        if (word.getArgumentList() != null){
                            for (String frameElement : word.getArgumentList().getArguments()){
                                if (!frameElement.contains("PREDICATE") && !frameElement.contains("NONE")){
                                    numberOfArguments++;
                                    found = true;
                                }
                                if (frameElement.contains("PREDICATE")){
                                    numberOfPredicates++;
                                }
                            }
                        }
                    }
                    if (found){
                        numberOfSentences++;
                    }
                }
            }
        }
        System.out.println("Sentences: " + numberOfSentences);
        System.out.println("Arguments: " + numberOfArguments);
        System.out.println("Predicates: " + numberOfPredicates);
    }

    @Test
    public void propBankStatistics(){
        System.out.println("ATIS");
        propBankStatisticsSingleFolder("../../Atis/Turkish-Phrase/");
        System.out.println("TOURISM");
        propBankStatisticsSingleFolder("../../Etstur/Turkish-Phrase/");
        System.out.println("PENN15");
        propBankStatisticsSingleFolder("../../Penn-Treebank/Turkish-Phrase/");
        System.out.println("PENN20");
        propBankStatisticsSingleFolder("../../Penn-Treebank-20/Turkish-Phrase/");
        System.out.println("KENET");
        propBankStatisticsSingleFolder("../../Kenet-Examples/Turkish-Phrase/");
        System.out.println("FRAMENET");
        propBankStatisticsMultipleFolder();
    }


}
