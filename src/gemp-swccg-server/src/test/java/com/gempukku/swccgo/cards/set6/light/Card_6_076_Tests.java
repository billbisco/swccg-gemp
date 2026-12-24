package com.gempukku.swccgo.cards.set6.light;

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

/** Strangle */
public class Card_6_076_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_76"); // Strangle
                    put("leia", "1_17"); // Leia Organa
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("6_162"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void StrangleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Strangle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(7, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A stormtrooper (power 1, ability 1) escorts this captive. */
    private VirtualTableScenario GetEscortScenario(String captive, boolean escortAlone) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        if (!escortAlone)
            scn.MoveCardsToLocation(site, scn.GetDSFiller(2));
        scn.CaptureCardWith(scn.GetDSFiller(1), captive == null ? scn.GetLSFiller(1) : scn.GetLSCard(captive));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    private void Strangle(VirtualTableScenario scn) {
        scn.LSPlayCard(scn.GetLSCard("card"), "Target an escort alone");
        scn.LSChooseCard(scn.GetDSFiller(1));
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
    }

    @Test
    public void StrangleEscortIsLostWhenDestinyPlusCaptivesPowerExceedsEscortsAbilityPlusPower() {
        var scn = GetEscortScenario(null, true);
        scn.PrepareLSDestiny(2); // 2 + 1 > 1 + 1
        Strangle(scn);
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSFiller(1), scn.GetLSCard("card"));
    }

    @Test
    public void StrangleEscortStaysWhenDestinyPlusCaptivesPowerEqualsEscortsAbilityPlusPower() {
        var scn = GetEscortScenario(null, true);
        scn.PrepareLSDestiny(1); // 1 + 1 = 1 + 1
        Strangle(scn);
        assertFalse(scn.LSReleaseDecisionAvailable());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        assertTrue(scn.GetLSFiller(1).isCaptive());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void StrangleEscortStaysWhenTheDestinyDrawFails() {
        var scn = GetEscortScenario("han", true);
        assertTrue(scn.GetPower(scn.GetLSCard("han")) > scn.GetPower(scn.GetDSFiller(1)) + scn.GetAbility(scn.GetDSFiller(1)));
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        scn.LSPlayCard(scn.GetLSCard("card"), "Target an escort alone");
        scn.LSChooseCard(scn.GetDSFiller(1));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertFalse(scn.LSReleaseDecisionAvailable());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        assertTrue(scn.GetLSCard("han").isCaptive());
    }

    @Test
    public void StrangleRequiresTheEscortToBeAlone() {
        var alone = GetEscortScenario(null, true);
        assertTrue(alone.LSCardPlayAvailable(alone.GetLSCard("card"), "Target an escort alone"));
        var accompanied = GetEscortScenario(null, false);
        assertFalse(accompanied.LSCardPlayAvailable(accompanied.GetLSCard("card")));
    }

    /** Han battles at the site where a stormtrooper escorts this captive. */
    private VirtualTableScenario GetBattleScenario(String captive) {
        var scn = GetEscortScenario(captive, false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void StrangleAddsOneBattleDestinyWhereLeiaIsAnEscortedCaptive() {
        var scn = GetBattleScenario("leia");
        assertEquals(0, scn.GetLSBattleDestinyCount());
        scn.LSPlayCard(scn.GetLSCard("card"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void StrangleDoesNotAddBattleDestinyWhereAnotherCharacterIsTheCaptive() {
        var scn = GetBattleScenario("han");
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
