package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_11_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shmi", "11_12");
                    put("quarters", "11_46");
                    put("threepio", "11_13");
                    put("c3po", "1_5");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20, 20,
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
    public void ShmiSkywalkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shmi").getBlueprint();

        assertEquals("Shmi Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.ALIEN);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    /** What Shmi uses to deploy. */
    private int DeployShmi(boolean toQuarters) {
        var scn = GetScenario();
        var shmi = scn.GetLSCard("shmi");
        var quarters = scn.GetLSCard("quarters");
        scn.StartGame();
        scn.MoveLocationToTable(quarters);
        scn.MoveCardsToLSHand(shmi);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        var site = toQuarters ? quarters : scn.GetLSStartingLocation();
        scn.LSDeployCardAndPassResponses(shmi, site);
        assertAtLocation(site, shmi);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ShmiSkywalkerDeploysFreeToSlaveQuartersOnly() {
        assertEquals(0, DeployShmi(true));
        assertEquals(2, DeployShmi(false));
    }

    @Test
    public void ShmiSkywalkerTakesTatooineThreepioIntoHandOncePerGame() {
        var scn = GetScenario();
        var shmi = scn.GetLSCard("shmi");
        var threepio = scn.GetLSCard("threepio");
        var c3po = scn.GetLSCard("c3po");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, shmi);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(threepio, c3po);
        scn.LSUseCardAction(shmi, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(threepio);
        scn.PassAllResponses();
        assertInHand(threepio);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(shmi));
    }

    /** Dark Side's total battle destiny after a draw of 5 at the site, with or without Shmi in the battle. */
    private int VaderDrawsFive(boolean shmiInBattle) {
        var scn = GetScenario();
        var shmi = scn.GetLSCard("shmi");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, trooper);
        scn.MoveCardsToLocation(shmiInBattle ? site : scn.GetLSStartingLocation(), shmi);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void ShmiSkywalkerSubtractsOneFromOpponentsBattleDestinyDrawsWhileInBattleAtSite() {
        // Vader himself adds 1
        assertEquals(6, VaderDrawsFive(false));
        assertEquals(5, VaderDrawsFive(true));
    }
}
