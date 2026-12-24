package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_261_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("nevar", "1_261");
                    put("garindan", "1_177");
                    put("trooper", "1_194");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void NevarYalnalStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nevar").getBlueprint();

        assertEquals("Nevar Yalnal", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    private void playNevarYalnal(VirtualTableScenario scn, boolean undercover, int destiny) {
        var site = scn.GetDSStartingLocation();
        var nevar = scn.GetDSCard("nevar");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("garindan"), scn.GetLSCard("leia"));
        if (undercover) scn.MakeCardGoUndercover(scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(nevar);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(nevar);
        scn.DSChooseCard(scn.GetDSCard("garindan"));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
    }


    @Test
    public void NevarYalnalMakesOpponentsSpyLostWithDestinyThree() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        playNevarYalnal(scn, false, 3);
        assertInZone(Zone.LOST_PILE, leia);
    }

    @Test
    public void NevarYalnalFailsWithDestinyTwo() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        playNevarYalnal(scn, false, 2);
        assertAtLocation(scn.GetDSStartingLocation(), leia);
    }

    @Test
    public void NevarYalnalAddsTwoAgainstAnUndercoverSpy() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        playNevarYalnal(scn, true, 1);
        assertInZone(Zone.LOST_PILE, leia);
    }

    @Test
    public void NevarYalnalAddsOnlyTwoAgainstAnUndercoverSpy() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        playNevarYalnal(scn, true, 0);
        assertAtLocation(scn.GetDSStartingLocation(), leia);
    }

    @Test
    public void NevarYalnalCannotBePlayedWithoutASpyOfEachPlayerAtSameSite() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var nevar = scn.GetDSCard("nevar");
        var garindan = scn.GetDSCard("garindan");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), garindan, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper, leia);
        scn.MoveCardsToDSHand(nevar);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(nevar));
    }
}
