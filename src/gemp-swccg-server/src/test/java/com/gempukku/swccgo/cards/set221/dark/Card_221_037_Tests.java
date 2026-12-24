package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_221_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("blaster", "1_152"); // Blaster
                    put("clash", "5_38"); // Clash Of Sabers
                    put("han", "1_11");
                    put("disguise", "2_36");
                }},
                new HashMap<>() {{
                    put("eisley", "221_37");
                    put("storm", "1_194"); // Stormtrooper
                    put("sand", "7_201"); // Sandtrooper
                    put("snow", "3_103");
                    put("vader", "1_168");
                    put("fett", "5_91");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void MosEisleyStatsAreCorrect() {
        /**
         * Title: Tatooine: Mos Eisley
         * Side: Dark
         * Type: Location
         * Subtype: Site
         * Uniqueness: Unique
         * Destiny: 0
         * Icons: Dark Force 2, Light Force 1, Exterior Site, Planet, Virtual Set 21
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("eisley").getBlueprint();
        assertEquals("Tatooine: Mos Eisley", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("eisley")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("eisley")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MosEisleyAddsOneToForfeitOfImperialStormtroopersAndToPowerOfSandtroopers() {
        var scn = Start();
        var eisley = scn.GetDSCard("eisley");
        var elsewhere = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, scn.GetDSCard("storm"), scn.GetDSCard("sand"), scn.GetDSCard("vader"), scn.GetDSCard("snow"));
        assertEquals(scn.GetDSCard("storm").getBlueprint().getForfeit() + 1, scn.GetForfeit(scn.GetDSCard("storm")), scn.epsilon);
        assertEquals(scn.GetDSCard("sand").getBlueprint().getForfeit() + 1, scn.GetForfeit(scn.GetDSCard("sand")), scn.epsilon);
        assertEquals(scn.GetDSCard("vader").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetDSCard("vader")), scn.epsilon);
        assertEquals(scn.GetDSCard("storm").getBlueprint().getPower(), scn.GetPower(scn.GetDSCard("storm")), scn.epsilon);
        assertEquals(scn.GetDSCard("sand").getBlueprint().getPower() + 1, scn.GetPower(scn.GetDSCard("sand")), scn.epsilon);
        scn.MoveCardsToLocation(elsewhere, scn.GetDSCard("storm"));
        assertEquals(scn.GetDSCard("storm").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetDSCard("storm")), scn.epsilon);
    }

    private VirtualTableScenario BattleAt(boolean atEisley) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        var site = atEisley ? scn.GetDSCard("eisley") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("storm"), scn.GetDSCard("sand"), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("clash"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        return scn;
    }

    @Test
    public void MosEisleyStormtroopersMayNotBeTargetedByBlasters() {
        //test1: blaster; test2: a lightsaber still may; test3: blaster at another site
        var scn = BattleAt(true);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("eisley"));
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("storm"), scn.GetDSCard("sand"))); //test1
        scn = BattleAt(true);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("eisley"));
        scn.LSUseCardAction(scn.GetLSCard("saber"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("storm"), scn.GetDSCard("sand"))); //test2
        scn = BattleAt(false);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("storm"), scn.GetDSCard("sand"))); //test3
    }

    @Test
    public void MosEisleyStormtroopersMayNotBeTargetedByClashOfSabers() {
        //test1: here; test2: at another site
        var scn = BattleAt(true);
        scn.LSPlayCard(scn.GetLSCard("clash"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("storm"), scn.GetDSCard("sand"))); //test1
        scn = BattleAt(false);
        scn.LSPlayCard(scn.GetLSCard("clash"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("storm"), scn.GetDSCard("sand"))); //test2
    }
}
