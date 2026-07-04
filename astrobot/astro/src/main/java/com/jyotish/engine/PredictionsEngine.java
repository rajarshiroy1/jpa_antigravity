package com.jyotish.engine;

import com.jyotish.engine.DasaCalculations.DasaPeriod;
import com.jyotish.engine.ShadbalaCalculations.PlanetStrength;
import com.jyotish.engine.AstroEngine.PlanetData;

import java.time.LocalDate;
import java.util.List;

public class PredictionsEngine {

    /**
     * Finds the active Mahadasa and Antardasa (Bhukti) for a target date.
     */
    public static DasaPeriod[] getActiveDasaPeriod(List<DasaPeriod> mahadasas, LocalDate targetDate) {
        for (DasaPeriod md : mahadasas) {
            if (!targetDate.isBefore(md.getStartDate()) && !targetDate.isAfter(md.getEndDate())) {
                for (DasaPeriod ad : md.getAntardasas()) {
                    if (!targetDate.isBefore(ad.getStartDate()) && !targetDate.isAfter(ad.getEndDate())) {
                        return new DasaPeriod[]{md, ad};
                    }
                }
                return new DasaPeriod[]{md, null};
            }
        }
        return null;
    }

    /**
     * Gets the BPHS & Brihat Jataka predictions for a Mahadasa Lord.
     */
    public static String getMahadasaPrediction(String lord) {
        switch (lord) {
            case "Sun":
                return "• Brihat Parasara Hora Shastra (BPHS): The Dasa of the Sun brings acquisition of wealth, royal or governmental favors, gains of lands, and authority. The native achieves honor and public respect. However, watch for body heat, minor fevers, or eye strains.\n\n• Brihat Jataka: During the Sun's period, the native acquires wealth through gold, weapons, and courageous deeds. Professional status rises, but mental anxiety and domestic friction may occur.";
            case "Moon":
                return "• Brihat Parasara Hora Shastra (BPHS): The Dasa of the Moon brings mental peace, emotional satisfaction, birth of children (particularly daughters), and acquisition of garments, ornaments, and cattle/liquids. Growth in trade is predicted.\n\n• Brihat Jataka: Public reputation expands, financial inflows are comfortable through liquid items or trade. The native enjoys pleasant travels and family comforts.";
            case "Mars":
                return "• Brihat Parasara Hora Shastra (BPHS): The Dasa of Mars brings gains from brothers, lands, buildings, and copper. It increases the native's courage, physical stamina, and competitive success. However, caution is advised regarding fire, tools, minor surgeries, and hot temper.\n\n• Brihat Jataka: Financial success through enterprise and bold actions. Minor disputes with relatives or skin irritation may occur. High drive and ambition.";
            case "Rahu":
                return "• Brihat Parasara Hora Shastra (BPHS): Rahu's Dasa brings sudden rise in career, foreign travel, success in foreign business, or unorthodox ventures. However, it can also induce periods of fear, confusion, sudden change of residence, and disputes with close ones.\n\n• Brihat Jataka: Rahu acts like Saturn; it yields gains from foreign sources or unexpected sectors, but demands caution against secret competitors.";
            case "Jupiter":
                return "• Brihat Parasara Hora Shastra (BPHS): Highly auspicious period. Jupiter's Dasa brings expansion of wisdom, birth of children, pilgrimage, association with mentors and holy people, professional honors, and comfortable vehicles.\n\n• Brihat Jataka: Rise in intellect, respect in society, spiritual growth, financial prosperity, and general household happiness.";
            case "Saturn":
                return "• Brihat Parasara Hora Shastra (BPHS): Saturn's Dasa represents structural growth, success in oil/coal/iron industries, or gains from ancestral lands. It demands heavy work, patience, and discipline. Delays, bodily weariness, or temporary isolation may be felt.\n\n• Brihat Jataka: Gain of authority, long-term stability, and spiritual maturity through perseverance. Caution against joint pain or excessive workload.";
            case "Mercury":
                return "• Brihat Parasara Hora Shastra (BPHS): Mercury's Dasa brings success in banking, commerce, mathematics, and writing. The native gains vehicles, friends, and intellectual accomplishments. The home environment is cheerful.\n\n• Brihat Jataka: Rapid growth of intellect, success in education or trade, pleasant conversations, witty ideas, and sound health.";
            case "Ketu":
                return "• Brihat Parasara Hora Shastra (BPHS): Ketu's Dasa induces spiritual inclination, detachment from material goals, interest in occult or deep meditation. Worldly matters may feel unstable, and minor physical wounds or wandering tendencies are possible.\n\n• Brihat Jataka: Ketu acts like Mars, bringing sudden intuitive realizations and spiritual purification, but also some domestic/professional separation.";
            case "Venus":
                return "• Brihat Parasara Hora Shastra (BPHS): The Dasa of Venus is highly pleasant, bringing enjoyment of cars, luxury garments, perfumes, and music. The native experiences marital happiness, domestic harmony, expansion of social circles, and financial prosperity.\n\n• Brihat Jataka: Sensory comforts, marriage or romance, purchase of assets, success in artistic fields, and a highly comfortable status.";
            default:
                return "General results of the major period of " + lord + ".";
        }
    }

    /**
     * Gets the combined BPHS Antardasa (Bhukti) prediction.
     */
    public static String getAntardasaPrediction(String mdLord, String adLord) {
        if (mdLord.equalsIgnoreCase(adLord)) {
            return "This is the Sva-Bhukti (self-period) of " + mdLord + ". It initiates the major cycle, bringing the core focus onto the significations of " + mdLord + ". A period of setting new foundations and adapting to the major planetary shift.";
        }

        String key = mdLord + "-" + adLord;
        switch (key) {
            case "Sun-Moon": return "Sun-Moon: Period of balanced power and emotions. Support from maternal figures and high administrative success. Peace of mind and professional growth.";
            case "Sun-Mars": return "Sun-Mars: High energy, victory over adversaries, gains from land and authority. Caution against accidents, fever, and excess impulsiveness.";
            case "Sun-Rahu": return "Sun-Rahu: Friction with superiors, confusion in goals, sudden foreign travels or changes. Caution against secret conspiracies and health concerns.";
            case "Sun-Jupiter": return "Sun-Jupiter: Highly auspicious. Gain of wealth, wisdom, and honor from rulers or government. Success in education and religious pursuits.";
            case "Sun-Saturn": return "Sun-Saturn: Period of delay, friction with father or authority figures, heavy responsibilities. One must practice discipline and patience.";
            case "Sun-Mercury": return "Sun-Mercury: Success in business, intellectual growth, pleasant travels, and pleasant speech. Happiness in domestic life.";
            case "Sun-Ketu": return "Sun-Ketu: Detachment from material gains, interest in spiritual fields. There can be minor bodily heat or travel-related distress.";
            case "Sun-Venus": return "Sun-Venus: Increase in comforts, luxury, and social status. Minor disagreements in marital life or partnership disputes.";

            case "Moon-Sun": return "Moon-Sun: Restlessness, high public activity, rise in status but minor friction in family life. Need to balance ego and emotion.";
            case "Moon-Mars": return "Moon-Mars: Financial gains through quick actions, courage. Minor blood pressure or emotional outbursts. Success in agricultural properties.";
            case "Moon-Rahu": return "Moon-Rahu: Emotional vulnerability, sleep disturbances, confusion, or fear. Beneficial for psychic insights but caution in partnerships.";
            case "Moon-Jupiter": return "Moon-Jupiter: Highly auspicious (Gaja-Kesari period). Wisdom, birth of children, happiness, respect, and accumulation of wealth.";
            case "Moon-Saturn": return "Moon-Saturn: Emotional isolation, hard work, delay in fruits of labor. Financial caution required. Good for structural stability.";
            case "Moon-Mercury": return "Moon-Mercury: Intellectual success, business gains, happiness in relations, and academic success. Peaceful family environment.";
            case "Moon-Ketu": return "Moon-Ketu: Spiritual inclination, deep intuition, detachment from worldly affairs. Minor stomach problems or emotional distancing.";
            case "Moon-Venus": return "Moon-Venus: Highly comfortable period. Gain of vehicle, beautiful clothes, domestic harmony, and fine arts pursuits.";

            case "Mars-Sun": return "Mars-Sun: Powerful period of authority, courage, and leadership. Success in competitive exams or court cases. Fever or heat-related issues.";
            case "Mars-Moon": return "Mars-Moon: Gains of wealth, happiness from mother, agricultural success. Mood swings or impulsiveness should be avoided.";
            case "Mars-Rahu": return "Mars-Rahu: Intense desires, sudden actions, obstacles, risk of injuries or disputes. Need to practice self-control and avoid speculation.";
            case "Mars-Jupiter": return "Mars-Jupiter: Success in ventures, birth of child, association with spiritual leaders, wealth, and general good health.";
            case "Mars-Saturn": return "Mars-Saturn: Extreme caution is advised. Clash of fire and ice energies. Obstacles, delays, disputes, or structural challenges. Patience is key.";
            case "Mars-Mercury": return "Mars-Mercury: Business activity, communication improvements, but potential verbal disputes. Focus on channeling energy into strategy.";
            case "Mars-Ketu": return "Mars-Ketu: High spiritual focus, mystical experiences. Materially challenging; avoid conflicts and be careful with tools or sharp objects.";
            case "Mars-Venus": return "Mars-Venus: Passionate period, gains through artistic projects, vehicles. Avoid indulgence and emotional complications.";

            case "Rahu-Sun": return "Rahu-Sun: Rise in status followed by sudden changes. Fear of authorities, eyes or heart strain. Practice humility and mindfulness.";
            case "Rahu-Moon": return "Rahu-Moon: Mood fluctuations, confusion, complex relationships. Focus on meditation, emotional grounding, and family stability.";
            case "Rahu-Mars": return "Rahu-Mars: High risk-taking tendency. Disputes, minor surgical procedures, or legal hassles. Exercise patience and avoid rash actions.";
            case "Rahu-Jupiter": return "Rahu-Jupiter: Guru-Chandal period. Growth in wealth but confusion regarding belief systems. Spiritual correction and expansion of knowledge.";
            case "Rahu-Saturn": return "Rahu-Saturn: Hard times, major restructuring, career delays. Patience, routine, and discipline will pave the path to ultimate success.";
            case "Rahu-Mercury": return "Rahu-Mercury: Reversal of obstacles. Growth in career, intelligence, business communication, and pleasant travels.";
            case "Rahu-Ketu": return "Rahu-Ketu: Major life transformations, feeling of loss followed by spiritual awakening. Restructuring of associations.";
            case "Rahu-Venus": return "Rahu-Venus: Comforts, exotic travels, artistic interests. Desires are high; maintain balance in financial and emotional matters.";

            case "Jupiter-Sun": return "Jupiter-Sun: High success in government, respect from teachers and elders. Spiritual illumination, good health, and professional rise.";
            case "Jupiter-Moon": return "Jupiter-Moon: Gaja-Kesari influence. Emotional bliss, financial gains, happiness in family, birth of children, and spiritual wisdom.";
            case "Jupiter-Mars": return "Jupiter-Mars: Energy combined with wisdom. Success in property, victory over rivals, spiritual and material growth.";
            case "Jupiter-Rahu": return "Jupiter-Rahu: Growth of wealth but minor confusion or unorthodox path. Success in foreign collaborations or spiritual discovery.";
            case "Jupiter-Saturn": return "Jupiter-Saturn: Dharmakarmadhipati influence. Steady progress, hard work leading to high respect, consolidation of wealth, and growth of wisdom.";
            case "Jupiter-Mercury": return "Jupiter-Mercury: Highly intellectual phase. Excellent for education, commerce, writing, and family peace. Very successful.";
            case "Jupiter-Ketu": return "Jupiter-Ketu: Interest in spiritual texts, pilgrimage, detachment. Minor separation from material comforts for inner growth.";
            case "Jupiter-Venus": return "Jupiter-Venus: Highly prosperous. Harmonious relations, marriage, gains of vehicles, and artistic achievements.";

            case "Saturn-Sun": return "Saturn-Sun: Classic adversarial period. Friction with fathers, authorities, or delays in promotions. Health demands care.";
            case "Saturn-Moon": return "Saturn-Moon: Sade Sati-like effects. Mental sadness, workload, learning valuable patience. Strong focus on duty and inner resilience.";
            case "Saturn-Mars": return "Saturn-Mars: Obstacles, heavy efforts required, friction. Guard against injuries or hot tempers. Channel energy into structured work.";
            case "Saturn-Rahu": return "Saturn-Rahu: Sudden disruptions, health concerns, secret worries. Good for long-term technical research or spiritual grounding.";
            case "Saturn-Jupiter": return "Saturn-Jupiter: Balance of hard work (Saturn) and wisdom (Jupiter). Rise in status, financial stability, and maturity in handling life.";
            case "Saturn-Mercury": return "Saturn-Mercury: Steady recovery from obstacles. Clear thinking, business success, learning new skills, and mental relaxation.";
            case "Saturn-Ketu": return "Saturn-Ketu: Spiritual inclination, detachment from professional stress. Minor health issues. Focus on inner silence.";
            case "Saturn-Venus": return "Saturn-Venus: Comforts, marital happiness, gains from old investments. Improved professional standard after initial delays.";

            case "Mercury-Sun": return "Mercury-Sun: Fame, success in writing or teaching, pleasant communication, professional growth, and gain of wealth.";
            case "Mercury-Moon": return "Mercury-Moon: Creative growth, pleasant conversations, success in fine arts or commerce, and comfortable travels.";
            case "Mercury-Mars": return "Mercury-Mars: Analytical thinking, verbal debate success. Caution against arguments and intellectual impatience.";
            case "Mercury-Rahu": return "Mercury-Rahu: Clever business strategies, foreign travel, success through media. Keep transactions transparent.";
            case "Mercury-Jupiter": return "Mercury-Jupiter: Excellent for knowledge, study, teaching, financial success, and joy in family relations.";
            case "Mercury-Saturn": return "Mercury-Saturn: Structured thinking, slow and steady progress in research or writing, financial consolidation.";
            case "Mercury-Ketu": return "Mercury-Ketu: Spiritual writing, intuitive insights. Minor communication misunderstandings or nervous exhaustion.";
            case "Mercury-Venus": return "Mercury-Venus: Aesthetic and material gains, pleasant relationships, success in luxury goods or creative writing.";

            case "Ketu-Sun": return "Ketu-Sun: Loss of confidence or health issues, travel, but high spiritual awakening. Avoid ego conflicts.";
            case "Ketu-Moon": return "Ketu-Moon: High emotional fluctuations, detachment, spiritual intuition. Focus on mental grounding.";
            case "Ketu-Mars": return "Ketu-Mars: Accidents, disputes, or sudden surgeries. Practice deep patience and avoid fire/tools.";
            case "Ketu-Rahu": return "Ketu-Rahu: Major changes, feeling of directionless, separation from comforts. Good for deep spiritual purification.";
            case "Ketu-Jupiter": return "Ketu-Jupiter: Auspicious spiritual progress, meeting mentors, pilgrimage, interest in philosophy, and mental peace.";
            case "Ketu-Saturn": return "Ketu-Saturn: Heavy load, delays, detachment. Seek inner discipline and regular spiritual practice.";
            case "Ketu-Mercury": return "Ketu-Mercury: Focus on study and reading, commercial recovery. Avoid overthinking and stress.";
            case "Ketu-Venus": return "Ketu-Venus: Relationship evaluations, creative focus, minor luxury expenses. Balance passion with logic.";

            case "Venus-Sun": return "Venus-Sun: Gain of honor, but relationship friction or eye discomfort. Balance desires with professional duties.";
            case "Venus-Moon": return "Venus-Moon: High prosperity, vehicles, comforts, domestic harmony, pleasant food and environment.";
            case "Venus-Mars": return "Venus-Mars: Creative energy, luxury purchases. Guard against emotional impulses and unnecessary expenses.";
            case "Venus-Rahu": return "Venus-Rahu: High ambitions, travels, interest in modern arts or foreign culture. Practice financial restraint.";
            case "Venus-Jupiter": return "Venus-Jupiter: Two Gurus aligning. Expansion of wealth, learning, birth of child, highly comfortable and auspicious.";
            case "Venus-Saturn": return "Venus-Saturn: Initial professional delay followed by durable success and relationship maturity.";
            case "Venus-Mercury": return "Venus-Mercury: Intellectual joy, travel, success in writing or speaking, commercial gains, and home comforts.";
            case "Venus-Ketu": return "Venus-Ketu: Detachment from relations or material goods, spiritual growth, interest in sacred arts.";

            default: return mdLord + "-" + adLord + ": Combined results of " + mdLord + " and " + adLord + " subperiods.";
        }
    }

    /**
     * Analyzes planet strengths and placements to generate customized dynamic commentary.
     */
    public static String getStrengthCommentary(String planetName, PlanetStrength strength, PlanetData pd) {
        if (strength == null || pd == null) return "";

        double totalBala = strength.getTotalShadbala();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("• Dynamic Strength Analysis for %s:\n", planetName));
        sb.append(String.format("  - Shadbala Total: %.2f Rupas. ", totalBala));

        if (totalBala >= 6.0) {
            sb.append("This is an exceptionally strong placement. The planet has the vitality to fully deliver its auspicious promises easily.");
        } else if (totalBala >= 5.0) {
            sb.append("This is a moderate strength placement. The planetary results will manifest with moderate effort and consistency.");
        } else {
            sb.append("The planet's structural strength is low in Shadbala. Auspicious BPHS promises might face minor delays, or require persistent effort/remedies to bear fruit.");
        }

        // Check specific Shadbala sub-strengths
        if (strength.getSthanaBala() > 2.5) {
            sb.append(" Positional strength (Sthana Bala) is high, indicating stable domestic or physical foundations.");
        }
        if (strength.getDigBala() > 1.0) {
            sb.append(" Directional strength (Dig Bala) is favorable, indicating clarity in taking action or guiding others.");
        }

        return sb.toString();
    }
}
