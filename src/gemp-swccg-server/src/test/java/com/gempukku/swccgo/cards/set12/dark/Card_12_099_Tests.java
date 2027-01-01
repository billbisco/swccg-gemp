package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Chokk */
public class Card_12_099_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("trooper", "1_28"); // Rebel Trooper
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "12_99"); // Chokk
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("blaster", "1_317"); // Imperial Blaster
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ChokkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Chokk", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CORUSCANT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BODYGUARD);
        }});
        assertEquals(Species.KLATOOINIAN, card.getSpecies());
    }

    @Test
    public void ChokkAddsTwoToDefenseValueOfYourAlienLeadersPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"), scn.GetDSCard("motti"));
        int jabba = scn.GetDefense(scn.GetDSCard("jabba"));
        int motti = scn.GetDefense(scn.GetDSCard("motti"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(jabba + 2, scn.GetDefense(scn.GetDSCard("jabba")));
        assertEquals(motti, scn.GetDefense(scn.GetDSCard("motti")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(jabba, scn.GetDefense(scn.GetDSCard("jabba")));
    }
    @Test
    public void ChokkPowerPlusThreeOnlyWhileDefendingBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("trooper"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("card")));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(4 + 3, scn.GetPower(scn.GetDSCard("card")));
    }
    @Test
    public void ChokkAddsTwoToTotalWeaponDestinyWhenFiringBlaster() {
        var scn = GetScenario();
        scn.StartGame();
        for (int destiny : new int[] {3, 2}) {
            scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("blaster"));
            scn.DSActivateForceCheat(3);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(4, scn.GetPower(scn.GetDSCard("card")));
            scn.PrepareDSDestiny(destiny);
            scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
            if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
            scn.PassAllResponses();
            assertEquals(destiny + 2 > 4, scn.GetLSCard("luke").isHit());
        }
    }

    /** Luke hits Vader with a lightsaber, which makes his forfeit 0 unless Chokk is present. */
    private VirtualTableScenario GetVaderHit(boolean chokkPresent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (chokkPresent) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.LSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("vader").isHit());
        return scn;
    }
    @Test
    public void ChokkPreventsForfeitOfYourCharactersPresentFromBeingReduced() {
        var scn = GetVaderHit(false);
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
        scn = GetVaderHit(true);
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
    }
}
