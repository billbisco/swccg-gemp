package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** Blasted Droid */
public class Card_5_132_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "5_132"); // Blasted Droid
                    put("trooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                    put("bossk", "4_92"); // Bossk
                    put("blaster2", "1_317"); // Imperial Blaster
                    put("projector", "1_319"); // Laser Projector
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlastedDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blasted Droid", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BlastedDroidFiresBlasterCarriedByTrooperForFreeAndHitTargetIsImmediatelyLost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("bossk"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("bossk"), scn.GetDSCard("blaster2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("blaster")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("blaster2")));
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("rebel"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void BlastedDroidFiresAutomatedWeapon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetDSCard("projector"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("projector"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("rebel"));
    }

    @Test
    public void BlastedDroidRequiresYourControlPhaseAndBlasterCarriedByTrooper() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("bossk"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard("bossk"), scn.GetDSCard("blaster2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
