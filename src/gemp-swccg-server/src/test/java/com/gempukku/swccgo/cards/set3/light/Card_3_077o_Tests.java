package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Medium Repeating Blaster Cannon (printed) */
public class Card_3_077o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_77o"); // ?
                    put("luke", "1_19"); // Luke Skywalker
                    put("guard", "1_26"); // Rebel Guard
                    put("eg4", "3_8"); // EG-4 (Eegee-Four)
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MediumRepeatingBlasterCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Medium Repeating Blaster Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.ARTILLERY, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
            add(Keyword.CANNON);
            add(Keyword.ARTILLERY_WEAPON_MAY_USE_DB_TRANSIT);
        }});
    }

    @Test
    public void MediumRepeatingBlasterCannonPrintedDeploysOnAnySite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), scn.GetLSCard("card")));
    }

    /** Luke has fired the cannon at Boba Fett (ability 3) and a stormtrooper (ability 1), drawing the given two destiny. */
    private VirtualTableScenario GetFired(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("eg4"), scn.GetDSCard("boba"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.LSChooseCards(scn.GetDSCard("boba"), scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void MediumRepeatingBlasterCannonPrintedHitsBothCharactersWhenTotalDestinyExceedsTotalAbility() {
        var scn = GetFired(2, 3);
        scn.LSChoose(scn.GetDSCard("boba").getBlueprint().getTitle());
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("boba").isHit());
        assertTrue(scn.GetDSCard("trooper").isHit());
    }

    @Test
    public void MediumRepeatingBlasterCannonPrintedMissesWhenTotalDestinyEqualsTotalAbility() {
        var scn = GetFired(2, 2);
        assertFalse(scn.GetDSCard("boba").isHit());
        assertFalse(scn.GetDSCard("trooper").isHit());
    }

    @Test
    public void MediumRepeatingBlasterCannonPrintedMayNotFireWithoutOwnWarriorPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("guard"), scn.GetLSCard("eg4"), scn.GetDSCard("boba"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Fire"));
    }
}
