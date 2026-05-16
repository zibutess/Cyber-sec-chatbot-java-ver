// -------------------------------------------------------
// Chatbot v2.0 - Cyber attack identification chatbot
// -------------------------------------------------------
// Author: Laura Dobravolskaitė
// Course: Information Technology
// Group: Third group
// Email: laura.dobravolskaite@mif.stud.vu.lt
// -------------------------------------------------------
// Description:
//
// A chatbot that helps to identify the cyber attack through 
// two simple steps: free input and yes/no question tree that
// finalizes the identification of the issue.
// -------------------------------------------------------
// Changes that were made from v1.0:
//
// 1. The mood escalation was fixed, so the mood escalates even 
// when yes/no questions are being asked;
//
// 2. The constant names were capitalized;
//
// 3. The very long yes_or_no_question_tree function was divided
// into many is_* functions for easier access and understanding of
// the code;
//
// 4. The reading of the username was moved out of the do while cycle
// with the intention of making the chat more personalised and interactive,
// f.e. when choosing to go again the bot directly calls the user by their
// name and the starting question differs from what it was, which allows
// the chatbot to be more interactive;
//
// 5. The yes/no question tree questions were put into a const vector and now
// are being accesed by indexation with the goal of separating data from the logic.
// -------------------------------------------------------

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class project1 {
    private static final int CATEGORIES = 14;

    private static final String[] ATTACK_NAMES = {
            "Social Engineering",
            "Phishing Link",
            "Malware",
            "Ransomware",
            "Credential Abuse",
            "Brute Force",
            "Denial of Service",
            "Man-in-the-Middle",
            "Injection Attack",
            "Database Attack",
            "Vulnerability Exploitation",
            "Zero-Day Exploit",
            "Advanced Persistent Threat",
            "Infrastructure Attack"
    };

    private static final int[] BASE_RISK = {
            30, 40, 50, 80, 40, 35, 60, 70, 65, 55, 45, 90, 85, 75
    };

    private static final List<List<String>> TREE_QUESTIONS = Arrays.asList(
            /* social engineering */
            Arrays.asList(
                    "Have you received any suspicious emails, calls, or messages? ",
                    "Were you requested to provide personal info or credentials? ",
                    "Did you click any link or attachment? "),
            /* malware/ransomware */
            Arrays.asList(
                    "Has your system been behaving abnormally or are files missing? ",
                    "Have you noticed any files being encrypted or inaccessible? ",
                    "Has a ransom been demanded? "),
            /* credential attack */
            Arrays.asList(
                    "Have you witnessed repeated login attempts on your accounts? ",
                    "Were they automated or very rapid attempts? "),
            /* stealth attack */
            Arrays.asList(
                    "Have you experienced persistent, subtle unusual behavior over a long period? "),
            /* injection attacks */
            Arrays.asList(
                    "Have you witnessed any database errors or unexpected input behavior? ",
                    "Is the target a database? "),
            /* interception attack */
            Arrays.asList(
                    "Have you noticed any certificate warnings or session hijacking symptoms? "),
            /* dos attack */
            Arrays.asList(
                    "Is your system or a service unavailable (e.g., website down)? "),
            /* vulnerability attacks */
            Arrays.asList(
                    "Is there any unpatched software or known vulnerability on your system? ",
                    "Is it a new exploit with no available patch? "),
            /* infrastructure attack */
            Arrays.asList(
                    "Are any IoT devices, industrial controls, or cloud servers affected? "));

    static class CyberAttacks {
        boolean maliciousIntent = false;
        boolean humanManipulation = false; // 0
        boolean emailOrLink = false; // 1
        boolean malwarePresent = false; // 2
        boolean ransomDemanded = false; // 3
        boolean credentialAbuse = false; // 4
        boolean bruteForcePattern = false; // 5
        boolean serviceDisruption = false; // 6
        boolean interception = false; // 7
        boolean injectionDetected = false; // 8
        boolean databaseTarget = false; // 9
        boolean vulnerabilityExploited = false; // 10
        boolean zeroDay = false; // 11
        boolean longTermStealth = false; // 12
        boolean infrastructureTarget = false; // 13
    }

    static class BotInfo {
        int riskScore = 0;
        String mood = "calm";
        int userAccuracyScore = 100;
        int[] confidenceLevel = new int[CATEGORIES];
        int treeDepth = 0;
    }

    private static String toLower(String s) {
        return s.toLowerCase();
    }

    private static boolean containsKeyword(String userInput, List<String> keywords) {
        String lowerInput = toLower(userInput);
        for (String kw : keywords) {
            if (lowerInput.contains(toLower(kw))) {
                return true;
            }
        }
        return false;
    }

    private static void botMood(BotInfo bot) {
        if (bot.riskScore >= 0 && bot.riskScore <= 24) {
            bot.mood = "calm";
        } else if (bot.riskScore >= 25 && bot.riskScore <= 49) {
            bot.mood = "alert";
        } else if (bot.riskScore >= 50 && bot.riskScore <= 69) {
            bot.mood = "concerned";
        } else if (bot.riskScore >= 70 && bot.riskScore <= 89) {
            bot.mood = "serious";
        } else if (bot.riskScore >= 90 && bot.riskScore <= 100) {
            bot.mood = "critical";
        }
        if (bot.riskScore > 100)
            bot.riskScore = 100;
        if (bot.riskScore < 0)
            bot.riskScore = 0;
    }

    private static void checkAccuracy(BotInfo bot) {
        if (bot.userAccuracyScore <= 0) {
            bot.userAccuracyScore = 0;
            System.out.println("\n[WARNING] Your answers are highly inconsistent. " +
                    "The chatbot's reliability may be compromised.\n");
        }
    }

    private static String applyMoodToQuestion(String question, String mood) {
        switch (mood) {
            case "calm":
                return question;
            case "alert":
                return question + "Please be attentive. ";
            case "concerned":
                return question + "This is important, please answer carefully. ";
            case "serious":
                return "URGENT: " + question + "Answer immediately! ";
            case "critical":
                return "CRITICAL: " + question + "RESPOND NOW! ";
            default:
                return question;
        }
    }

    private static String checkAnswer(BotInfo bot, String question, String userName, Scanner scanner) {
        botMood(bot);
        String moodQuestion = applyMoodToQuestion(question, bot.mood);

        String prefix;
        switch (bot.mood) {
            case "calm":
                prefix = "[Calm] ";
                break;
            case "alert":
                prefix = "[Alert] ";
                break;
            case "concerned":
                prefix = "[Concerned] ";
                break;
            case "serious":
                prefix = "[Serious] ";
                break;
            case "critical":
                prefix = "[CRITICAL] ";
                break;
            default:
                prefix = "";
        }

        String fullQuestion = prefix + "Mr./Mrs. " + userName + ", " + moodQuestion;

        while (true) {
            System.out.print(fullQuestion);
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("yes") || answer.equals("no") || answer.equals("stop")) {
                System.out.println("The answer was successfully read!\n");
                return answer;
            }
            System.out.println("Please answer with 'yes', 'no', or 'stop'.");
        }
    }

    private static void parseString(CyberAttacks attack, BotInfo bot, String userInput) {
        String input = toLower(userInput);

        List<String> maliciousKeywords = Arrays.asList(
                "hacked", "unauthorized", "breached", "compromised", "attacked", "exploited", "scammed", "virus");
        if (containsKeyword(input, maliciousKeywords))
            attack.maliciousIntent = true;

        List<String> humanKeywords = Arrays.asList(
                "email", "sms", "text message", "call", "fake link", "verification", "otp", "impersonation");
        if (containsKeyword(input, humanKeywords)) {
            attack.humanManipulation = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[0] += 15;
            bot.riskScore += 15;
        }

        List<String> linkKeywords = Arrays.asList(
                "link", "url", "attachment", "click", "fake website");
        if (containsKeyword(input, linkKeywords)) {
            attack.emailOrLink = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[1] += 10;
        }

        List<String> malwareKeywords = Arrays.asList(
                "virus", "trojan", "worm", "spyware", "ransomware", "infected", "malware", "encrypted", "rootkit");
        if (containsKeyword(input, malwareKeywords)) {
            attack.malwarePresent = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[2] += 20;
        }

        List<String> ransomKeywords = Arrays.asList(
                "bitcoin", "ransom", "pay to unlock", "cryptocurrency");
        if (containsKeyword(input, ransomKeywords)) {
            attack.ransomDemanded = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[3] += 25;
            bot.riskScore += 25; // Fixed: was 20 in Java, should be 25
        }

        List<String> credentialKeywords = Arrays.asList(
                "unauthorized login", "password reset", "locked out", "login attempts", "credentials");
        if (containsKeyword(input, credentialKeywords)) {
            attack.credentialAbuse = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[4] += 20;
            bot.riskScore += 15;
        }

        List<String> bruteKeywords = Arrays.asList(
                "many login attempts", "repeated attempts", "guessing passwords");
        if (containsKeyword(input, bruteKeywords)) {
            attack.bruteForcePattern = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[5] += 15;
            bot.riskScore += 25;
        }

        List<String> dosKeywords = Arrays.asList(
                "website down", "server down", "traffic spike", "overwhelmed", "unavailable");
        if (containsKeyword(input, dosKeywords)) {
            attack.serviceDisruption = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[6] += 20;
            bot.riskScore += 25;
        }

        List<String> mitmKeywords = Arrays.asList(
                "man in the middle", "certificate warning", "session hijack", "data intercepted");
        if (containsKeyword(input, mitmKeywords)) {
            attack.interception = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[7] += 25;
            bot.riskScore += 30;
        }

        List<String> injectionKeywords = Arrays.asList(
                "sql error", "database error", "script injected", "input exploited");
        if (containsKeyword(input, injectionKeywords)) {
            attack.injectionDetected = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[8] += 25;
            bot.riskScore += 25;
        }

        List<String> databaseKeywords = Arrays.asList(
                "database", "sql", "query failed");
        if (containsKeyword(input, databaseKeywords)) {
            attack.databaseTarget = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[9] += 10;
            bot.riskScore += 30;
        }

        List<String> vulnKeywords = Arrays.asList(
                "vulnerability", "unpatched", "security hole", "software flaw");
        if (containsKeyword(input, vulnKeywords)) {
            attack.vulnerabilityExploited = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[10] += 15;
            bot.riskScore += 10;
        }

        List<String> zeroKeywords = Arrays.asList(
                "unknown vulnerability", "no patch", "new exploit");
        if (containsKeyword(input, zeroKeywords)) {
            attack.zeroDay = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[11] += 20;
            bot.riskScore += 45;
        }

        List<String> stealthKeywords = Arrays.asList(
                "undetected for months", "persistent access", "backdoor", "advanced persistent threat", "apt",
                "long-term breach", "covert intrusion", "silent access", "gradual file changes",
                "system slowly compromised");
        if (containsKeyword(input, stealthKeywords)) {
            attack.longTermStealth = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[12] += 25;
            bot.riskScore += 30;
        }

        List<String> infraKeywords = Arrays.asList(
                "iot", "camera hacked", "industrial control", "cloud server");
        if (containsKeyword(input, infraKeywords)) {
            attack.infrastructureTarget = true;
            attack.maliciousIntent = true;
            bot.confidenceLevel[13] += 20;
            bot.riskScore += 20;
        }

        for (int i = 0; i < CATEGORIES; i++) {
            if (bot.confidenceLevel[i] > 100)
                bot.confidenceLevel[i] = 100;
            if (bot.confidenceLevel[i] < 0)
                bot.confidenceLevel[i] = 0;
        }
        if (bot.riskScore > 100)
            bot.riskScore = 100;
        if (bot.riskScore < 0)
            bot.riskScore = 0;
    }

    private static int isSocialEngineering(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        String userAnswer;
        userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(0).get(0), userName, scanner);
        if (userAnswer.equals("stop"))
            return -1;
        if (userAnswer.equals("yes")) {
            bot.riskScore += 15;
            userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(0).get(1), userName, scanner);
            if (userAnswer.equals("stop"))
                return -1;
            if (userAnswer.equals("yes")) {
                userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(0).get(2), userName, scanner);
                if (userAnswer.equals("stop"))
                    return -1;
                if (userAnswer.equals("yes")) {
                    attack.emailOrLink = true;
                    bot.confidenceLevel[1] = 100;
                    bot.riskScore += BASE_RISK[1] + 10;
                    return 1;
                } else {
                    attack.humanManipulation = true;
                    bot.confidenceLevel[0] = 100;
                    bot.riskScore += BASE_RISK[0] + 5;
                    return 1;
                }
            } else {
                attack.humanManipulation = true;
                bot.confidenceLevel[0] = 100;
                bot.riskScore += BASE_RISK[0] + 5;
                return 1;
            }
        } else {
            bot.userAccuracyScore -= 10;
            checkAccuracy(bot);
            bot.riskScore += 10;
            return 0;
        }
    }

    private static int isMalwareRansomware(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        String userAnswer;
        userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(1).get(0), userName, scanner);
        if (userAnswer.equals("stop"))
            return -1;
        if (userAnswer.equals("yes")) {
            bot.riskScore += 15;
            userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(1).get(1), userName, scanner);
            if (userAnswer.equals("stop"))
                return -1;
            if (userAnswer.equals("yes")) {
                bot.riskScore += 20;
                userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(1).get(2), userName, scanner);
                if (userAnswer.equals("stop"))
                    return -1;
                if (userAnswer.equals("yes")) {
                    attack.ransomDemanded = true;
                    bot.confidenceLevel[3] = 100;
                    bot.riskScore += BASE_RISK[3] + 10;
                    return 1;
                } else {
                    attack.malwarePresent = true;
                    bot.confidenceLevel[2] = 100;
                    bot.riskScore += BASE_RISK[2] + 10;
                    return 1;
                }
            } else {
                attack.malwarePresent = true;
                bot.confidenceLevel[2] = 100;
                bot.riskScore += BASE_RISK[2] + 5;
                return 1;
            }
        } else {
            bot.userAccuracyScore -= 10;
            checkAccuracy(bot);
            bot.riskScore += 10;
            return 0;
        }
    }

    private static int isCredentialAttacks(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        String userAnswer;
        userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(2).get(0), userName, scanner);
        if (userAnswer.equals("stop"))
            return -1;
        if (userAnswer.equals("yes")) {
            bot.riskScore += 25;
            userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(2).get(1), userName, scanner);
            if (userAnswer.equals("stop"))
                return -1;
            if (userAnswer.equals("yes")) {
                attack.bruteForcePattern = true;
                bot.confidenceLevel[5] = 100;
                bot.riskScore += BASE_RISK[5] + 5;
                return 1;
            } else {
                attack.credentialAbuse = true;
                bot.confidenceLevel[4] = 100;
                bot.riskScore += BASE_RISK[4] + 5;
                return 1;
            }
        } else {
            bot.userAccuracyScore -= 10;
            checkAccuracy(bot);
            bot.riskScore += 10;
            return 0;
        }
    }

    private static int isStealthAttack(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        String userAnswer;
        userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(3).get(0), userName, scanner);
        if (userAnswer.equals("stop"))
            return -1;
        if (userAnswer.equals("yes")) {
            attack.longTermStealth = true;
            bot.confidenceLevel[12] = 100;
            bot.riskScore += BASE_RISK[12] + 10;
            return 1;
        } else {
            bot.userAccuracyScore -= 10;
            checkAccuracy(bot);
            bot.riskScore += 10;
            return 0;
        }
    }

    private static int isInjectionAttacks(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        String userAnswer;
        userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(4).get(0), userName, scanner);
        if (userAnswer.equals("stop"))
            return -1;
        if (userAnswer.equals("yes")) {
            bot.riskScore += 40;
            userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(4).get(1), userName, scanner);
            if (userAnswer.equals("stop"))
                return -1;
            if (userAnswer.equals("yes")) {
                attack.databaseTarget = true;
                bot.confidenceLevel[9] = 100;
                bot.riskScore += BASE_RISK[9] + 5;
                return 1;
            } else {
                attack.injectionDetected = true;
                bot.confidenceLevel[8] = 100;
                bot.riskScore += BASE_RISK[8] + 10;
                return 1;
            }
        } else {
            bot.userAccuracyScore -= 10;
            checkAccuracy(bot);
            bot.riskScore += 10;
            return 0;
        }
    }

    private static int isInterceptionAttack(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        String userAnswer;
        userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(5).get(0), userName, scanner);
        if (userAnswer.equals("stop"))
            return -1;
        if (userAnswer.equals("yes")) {
            attack.interception = true;
            bot.confidenceLevel[7] = 100;
            bot.riskScore += BASE_RISK[7] + 10;
            return 1;
        } else {
            bot.userAccuracyScore -= 10;
            checkAccuracy(bot);
            bot.riskScore += 10;
            return 0;
        }
    }

    private static int isDosAttack(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        String userAnswer;
        userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(6).get(0), userName, scanner);
        if (userAnswer.equals("stop"))
            return -1;
        if (userAnswer.equals("yes")) {
            attack.serviceDisruption = true;
            bot.confidenceLevel[6] = 100;
            bot.riskScore += BASE_RISK[6] + 10;
            return 1;
        } else {
            bot.userAccuracyScore -= 10;
            checkAccuracy(bot);
            bot.riskScore += 10;
            return 0;
        }
    }

    private static int isVulnerabilityAttacks(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        String userAnswer;
        userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(7).get(0), userName, scanner);
        if (userAnswer.equals("stop"))
            return -1;
        if (userAnswer.equals("yes")) {
            bot.riskScore += 55;
            userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(7).get(1), userName, scanner);
            if (userAnswer.equals("stop"))
                return -1;
            if (userAnswer.equals("yes")) {
                attack.zeroDay = true;
                bot.confidenceLevel[11] = 100;
                bot.riskScore += BASE_RISK[11] + 10;
                return 1;
            } else {
                attack.vulnerabilityExploited = true;
                bot.confidenceLevel[10] = 100;
                bot.riskScore += BASE_RISK[10] + 5;
                return 1;
            }
        } else {
            bot.userAccuracyScore -= 10;
            checkAccuracy(bot);
            bot.riskScore += 15;
            return 0;
        }
    }

    private static int isInfrastructureAttack(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        String userAnswer;
        userAnswer = checkAnswer(bot, TREE_QUESTIONS.get(8).get(0), userName, scanner);
        if (userAnswer.equals("stop"))
            return -1;
        if (userAnswer.equals("yes")) {
            attack.infrastructureTarget = true;
            bot.confidenceLevel[13] = 100;
            bot.riskScore += BASE_RISK[13] + 10;
            return 1;
        } else {
            bot.userAccuracyScore -= 10;
            checkAccuracy(bot);
            bot.riskScore += 15;
            return 0;
        }
    }

    private static void yesOrNoQuestionTree(CyberAttacks attack, BotInfo bot, String userName, Scanner scanner) {
        System.out.println("Please answer with 'yes' or 'no' (or 'stop' to exit).\n");

        int maxConf = 0, focus = -1;
        for (int i = 0; i < CATEGORIES; i++) {
            if (bot.confidenceLevel[i] > maxConf) {
                maxConf = bot.confidenceLevel[i];
                focus = i;
            }
        }
        if (maxConf == 0)
            focus = -1;

        if (!attack.maliciousIntent) {
            String userAnswer = checkAnswer(bot, "Have you noticed any unusual activity on your device? ", userName,
                    scanner);
            if (userAnswer.equals("stop"))
                return;
            if (userAnswer.equals("no")) {
                System.out.println("Mr./Mrs. " + userName +
                        ", I, cyber security attack identification chatbot, have come to conclusion," +
                        " that you aren't experiencing a cyber security attack");
                return;
            }
            attack.maliciousIntent = true;
            bot.riskScore += 25;
        }

        int result;

        if ((focus == -1 || focus == 0 || focus == 1) && bot.confidenceLevel[0] < 100 && bot.confidenceLevel[1] < 100) {
            result = isSocialEngineering(attack, bot, userName, scanner);
            if (result == -1)
                return;
            if (result == 1){
                gotoConclusion(attack, bot, userName);
                return;
            } 
        }

        if ((focus == -1 || focus == 2 || focus == 3) && bot.confidenceLevel[2] < 100 && bot.confidenceLevel[3] < 100) {
            result = isMalwareRansomware(attack, bot, userName, scanner);
            if (result == -1)
                return;
            if (result == 1){
                gotoConclusion(attack, bot, userName);
                return;
            }   
        }

        if ((focus == -1 || focus == 4 || focus == 5) && bot.confidenceLevel[4] < 100 && bot.confidenceLevel[5] < 100) {
            result = isCredentialAttacks(attack, bot, userName, scanner);
            if (result == -1)
                return;
            if (result == 1){
                gotoConclusion(attack, bot, userName);
                return;
            }  
        }

        if ((focus == -1 || focus == 12) && bot.confidenceLevel[12] < 100) {
            result = isStealthAttack(attack, bot, userName, scanner);
            if (result == -1)
                return;
            if (result == 1){
                gotoConclusion(attack, bot, userName);
                return;
            }   
        }

        if ((focus == -1 || focus == 8 || focus == 9) && bot.confidenceLevel[8] < 100 && bot.confidenceLevel[9] < 100) {
            result = isInjectionAttacks(attack, bot, userName, scanner);
            if (result == -1)
                return;
            if (result == 1){
                gotoConclusion(attack, bot, userName);
                return;
            } 
        }

        if ((focus == -1 || focus == 7) && bot.confidenceLevel[7] < 100) {
            result = isInterceptionAttack(attack, bot, userName, scanner);
            if (result == -1)
                return;
            if (result == 1){
                gotoConclusion(attack, bot, userName);
                return;
            }
        }

        if ((focus == -1 || focus == 6) && bot.confidenceLevel[6] < 100) {
            result = isDosAttack(attack, bot, userName, scanner);
            if (result == -1)
                return;
            if (result == 1){
                gotoConclusion(attack, bot, userName);
                return;
            }
        }

        if ((focus == -1 || focus == 10 || focus == 11) && bot.confidenceLevel[10] < 100
                && bot.confidenceLevel[11] < 100) {
            result = isVulnerabilityAttacks(attack, bot, userName, scanner);
            if (result == -1)
                return;
            if (result == 1){
                gotoConclusion(attack, bot, userName);
                return;
            }
        }

        if ((focus == -1 || focus == 13) && bot.confidenceLevel[13] < 100) {
            result = isInfrastructureAttack(attack, bot, userName, scanner);
            if (result == -1)
                return;
            if (result == 1){
                gotoConclusion(attack, bot, userName);
                return;
            }
        }

        System.out.println("Mr./Mrs. " + userName +
                ", I, cyber security attack identification chatbot, have come to conclusion," +
                " that you aren't experiencing a cyber security attack" +
                " OR the cyber attack is not yet registered into my database");
        return;
    }

    private static void gotoConclusion(CyberAttacks attack, BotInfo bot, String userName) {
        botMood(bot);
        if (bot.riskScore > 100)
            bot.riskScore = 100;
        if (bot.riskScore < 0)
            bot.riskScore = 0;
        if (bot.userAccuracyScore < 0)
            bot.userAccuracyScore = 0;
        checkAccuracy(bot);

        System.out.println("\n" + "-".repeat(50));
        int finalIndex = 0;
        for (int i = 0; i < CATEGORIES; i++) {
            if (bot.confidenceLevel[i] == 100) {
                finalIndex = i;
                break;
            }
        }
        System.out.println("Classification: " + ATTACK_NAMES[finalIndex]);
        System.out.println("Risk Score: " + bot.riskScore + "/100");
        System.out.println("User Accuracy: " + bot.userAccuracyScore + "%");
        System.out.println("-".repeat(50));
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String userChoice;
        String userName = "";
        boolean again = false;

        System.out.println("Welcome to the Cyber Security Attack Identification Chatbot!");
        System.out.print("First, what is your name? ");
        userName = scanner.nextLine().trim();

        do {
            CyberAttacks attack = new CyberAttacks();
            BotInfo bot = new BotInfo();
            String userDescription;

            if (!again) {
                System.out.println("\nHello, " + userName + ". Please describe the issues you are facing:");
            } else {
                System.out.println("\nHello again, " + userName + ". Please describe other (or same) issues you are facing:");
            }

            userDescription = scanner.nextLine();

            parseString(attack, bot, userDescription);
            botMood(bot);

            System.out.println("\n" + "-".repeat(50));
            System.out.println("Initial analysis complete. Risk score: " + bot.riskScore + " (Mood: " + bot.mood + ")");
            System.out.println("-".repeat(50));

            System.out.println("If at any time you wish to stop the chatbot, just enter 'stop'.\n");
            yesOrNoQuestionTree(attack, bot, userName, scanner);

            System.out.print(
                    "\nIf you wish to go again, please enter 'again'; if not, press enter or type anything else: ");
            userChoice = scanner.nextLine().trim().toLowerCase();
            if (userChoice.equals("again")) {
                again = true;
            }
        } while (userChoice.equals("again"));

        System.out.println("Thank you for using the chatbot. Stay safe online!");
        scanner.close();
    }
}