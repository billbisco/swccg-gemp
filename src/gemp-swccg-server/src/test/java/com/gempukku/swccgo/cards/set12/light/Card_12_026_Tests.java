package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Saché */
public class Card_12_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sache", "12_26"); // Sache
                    put("card", "12_26"); // Sache
                    put("amidala", "12_23"); // Queen Amidala, Ruler Of Naboo
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SacheStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sache", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.HANDMAIDEN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.SACHE);
        }});
    }

    @Test
    public void SacheAddsTwoToOwnPowerAndAmidalasDefenseAtSameSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("amidala"));
        int defense = scn.GetDefense(scn.GetLSCard("amidala"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("amidala"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(defense + 2, scn.GetDefense(scn.GetLSCard("amidala")));
        assertEquals(2, scn.GetPower(scn.GetLSCard("amidala")));
    }

    /** Vader battles Saché at Marketplace and Light Side forfeits her. */
    private VirtualTableScenario GetForfeited(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DrainLSForcePileTo(force);
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromReserveDeck(3);
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.DSPass();
        return scn;
    }

    @Test
    public void SacheMayUseTwoForceToReturnToHandWhenJustLostInBattle() {
        var scn = GetForfeited(2);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("card"));
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void SacheStaysLostWhenReturnDeclined() {
        var scn = GetForfeited(2);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Take into hand"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void SacheMayNotReturnToHandWithOneForce() {
        var scn = GetForfeited(1);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertFalse(scn.ActionAvailable(scn.LS, scn.GetLSCard("card"), "Take into hand"));
    }
}
