package com.gempukku.swccgo.cards.set4.dark;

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

/** IG-88's Pulse Cannon (printed) */
public class Card_4_178o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "14_26"); // Queen Amidala
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_178o"); // ?
                    put("ig88", "4_101"); // IG-88
                    put("trooper", "1_194"); // Stormtrooper
                    put("mosep", "2_97"); // Mosep
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IG88sPulseCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("IG-88's Pulse Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANNON);
        }});
    }

    @Test
    public void IG88sPulseCannonPrintedUsesOneForceToDeployOnIG88() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ig88"), scn.GetDSCard("mosep"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(1);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("mosep")));
        scn.DSChooseCard(scn.GetDSCard("ig88"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("ig88"), scn.GetDSCard("card")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void IG88sPulseCannonPrintedUsesFourForceToDeployOnOtherWarrior() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("mosep"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("mosep")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("card")));
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void IG88sPulseCannonPrintedAddsTwoToPower() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ig88"));
        int power = scn.GetPower(scn.GetDSCard("ig88"));
        scn.AttachCardsTo(scn.GetDSCard("ig88"), scn.GetDSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("ig88")));
    }

    /** IG-88 has fired at Amidala for 1 Force, drawing the given destiny. */
    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ig88"), scn.GetLSCard("amidala"));
        scn.AttachCardsTo(scn.GetDSCard("ig88"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("amidala"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void IG88sPulseCannonPrintedHitsWhenDestinyMinusOneExceedsAbility() {
        var scn = GetFired(6);
        assertTrue(scn.GetLSCard("amidala").isHit());
    }

    @Test
    public void IG88sPulseCannonPrintedMissesWhenDestinyMinusOneEqualsAbility() {
        var scn = GetFired(5);
        assertFalse(scn.GetLSCard("amidala").isHit());
        assertEquals(3, scn.GetPower(scn.GetLSCard("amidala")));
    }

    @Test
    public void IG88sPulseCannonPrintedReducesPowerAndForfeitWhenDestinyIsZero() {
        var scn = GetFired(0);
        assertFalse(scn.GetLSCard("amidala").isHit());
        assertEquals(2, scn.GetPower(scn.GetLSCard("amidala")));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("amidala")));
    }

    @Test
    public void IG88sPulseCannonPrintedTargetsTwoCharactersForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ig88"), scn.GetLSCard("amidala"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("ig88"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("card"), "at 2 targets");
        scn.DSChooseCards(scn.GetLSCard("amidala"), scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }
}
