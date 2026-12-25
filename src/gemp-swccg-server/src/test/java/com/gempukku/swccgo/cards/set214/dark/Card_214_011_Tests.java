package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Dead Speak! */
public class Card_214_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "214_11");
                    put("finish", "208_40");
                    put("throne", "214_4");
                    put("returned", "214_8");
                    put("emperor", "9_109");
                    put("kylo", "204_43");
                    put("vader", "1_168");
                    put("jakku", "204_51");
                    put("dathomir", "1_289");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheDeadSpeakStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Dead Speak!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_14);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheDeadSpeakDeploysOnlyWithIWillFinishWhatYouStartedOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("finish"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
    }

    /** The attrition against Light Side in a battle of this character against Luke, with this Emperor on Exegol and a destiny of 3. */
    private int GetAttrition(String character, String emperor) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard(emperor));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void TheDeadSpeakAddsTwoToAttritionWhereKyloIsWhileEpisodeVIIEmperorOnExegol() {
        assertEquals(3 + 2, GetAttrition("kylo", "returned"));
        assertEquals(3 + 1, GetAttrition("vader", "returned")); // Vader adds 1 to his battle destiny draws
        assertEquals(3, GetAttrition("kylo", "emperor"));
    }

    @Test
    public void TheDeadSpeakDeploysEpisodeVIIBattlegroundSystemOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("jakku"), scn.GetDSCard("dathomir"), scn.GetDSCard("vader"));
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("returned"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("jakku"), scn.GetDSCard("dathomir"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("jakku")))
            scn.DSChooseCard(scn.GetDSCard("jakku"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("jakku"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void TheDeadSpeakNeedsEpisodeVIIEmperorOnExegolToDeploySystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("emperor"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
