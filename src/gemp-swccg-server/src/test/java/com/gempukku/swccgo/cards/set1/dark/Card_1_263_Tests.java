package com.gempukku.swccgo.cards.set1.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Overload */
public class Card_1_263_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "1_263"); // Overload
                    put("tusken", "1_196"); // Tusken Raider
                    put("stick", "1_315"); // Gaderffii Stick
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("rifle", "1_312"); // Blaster Rifle
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OverloadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Overload", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetPlayed(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("tusken"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("tusken"), scn.GetDSCard("stick"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("blaster"), scn.GetDSCard("rifle")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("stick")));
        scn.DSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void OverloadMakesWeaponLostOnlyIfDestinyIsLessThanItsDestinyNumber() {
        var scn = GetPlayed(2);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("blaster"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn = GetPlayed(3);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster")));
    }

    @Test
    public void OverloadAlsoMakesCharacterCarryingWeaponLostIfDestinyIsZero() {
        var scn = GetPlayed(0);
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(Zone.LOST_PILE, scn.GetLSCard("trooper").getZone());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("blaster").getZone());
    }
}
