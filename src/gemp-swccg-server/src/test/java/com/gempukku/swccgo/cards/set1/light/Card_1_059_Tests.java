package com.gempukku.swccgo.cards.set1.light;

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

/** Plastoid Armor */
public class Card_1_059_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_59"); // Plastoid Armor
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("chewie", "2_3"); // Chewbacca
                    put("bay", "1_124"); // Death Star: Docking Bay 327
                }},
                new HashMap<>() {{
                    put("soldier", "1_194"); // Stormtrooper
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PlastoidArmorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Plastoid Armor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your turn: the given character of your opponent was just forfeited from a battle with Chewbacca at the site; Luke is at Docking Bay 327 and Leia is not on the Death Star. */
    private VirtualTableScenario GetJustLost(String victim, boolean onDeathStar) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        var site = onDeathStar ? scn.GetLSCard("bay") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetDSCard(victim));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(scn.GetDSCard(victim));
        return scn;
    }

    /** Plastoid Armor deployed on Docking Bay 327, targeting Leia. */
    private VirtualTableScenario GetDeployed() {
        var scn = GetJustLost("soldier", true);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("bay"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("luke"), scn.GetLSCard("chewie")));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetLSCard("card")));
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void PlastoidArmorDeploysOnDeathStarSiteWhereStormtrooperWasJustLostAndTargetsCharacterNotOnDeathStar() {
        var scn = GetDeployed();
        assertEquals(3, scn.GetPower(scn.GetLSCard("leia")));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("leia")));
    }

    @Test
    public void PlastoidArmorMayNotDeployWhenOtherImperialWasLostOrStormtrooperWasLostElsewhere() {
        var scn = GetJustLost("motti", true);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn = GetJustLost("soldier", false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void PlastoidArmorMayNotDeployDuringDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void PlastoidArmorRelocatesToTargetAndDisguisesTargetWhenTargetReachesIt() {
        var scn = GetDeployed();
        var leia = scn.GetLSCard("leia");
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), leia);
        scn.SkipToPhase(Phase.MOVE);
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.IsAttachedTo(leia, scn.GetLSCard("card")));
        assertEquals(3 + 2, scn.GetPower(leia));
        assertEquals(6 + 2, scn.GetForfeit(leia));
        assertEquals(5, scn.GetArmor(leia));
        assertTrue(scn.HasKeyword(leia, Keyword.SPY));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        assertFalse(scn.HasKeyword(scn.GetLSCard("luke"), Keyword.SPY));
    }
}
