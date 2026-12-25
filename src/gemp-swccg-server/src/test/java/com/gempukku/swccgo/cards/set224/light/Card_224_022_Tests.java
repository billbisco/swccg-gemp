package com.gempukku.swccgo.cards.set224.light;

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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_224_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dune", "224_22");
                    put("tapes", "203_14");
                    put("obi", "1_21");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("commander", "2_91");
                    put("curse", "2_88");
                    put("luke2", "1_194");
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
    public void TatooineDuneSeaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dune").getBlueprint();

        assertEquals("Tatooine: Dune Sea", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("dune")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("dune")));
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_24);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int ObiWanDeployCost(boolean tapesHere) {
        var scn = GetScenario();
        var dune = scn.GetLSCard("dune");
        var tapes = scn.GetLSCard("tapes");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.AttachCardsTo(tapesHere ? dune : scn.GetLSStartingLocation(), tapes);
        scn.MoveCardsToLSHand(obi);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(obi, dune);
        assertAtLocation(dune, obi);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void TatooineDuneSeaObiWanDeploysForThreeLessWhileStolenDataTapesHere() {
        assertEquals(2, ObiWanDeployCost(true));
        assertEquals(5, ObiWanDeployCost(false));
    }

    private int DarkSideDraws(String...characters) {
        var scn = GetScenario();
        var dune = scn.GetLSCard("dune");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, trooper);
        for (var name : characters) scn.MoveCardsToLocation(dune, scn.GetDSCard(name));
        scn.DSStartBattleAndSkipToWeaponsSegment(dune);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void TatooineDuneSeaDarkSideNeedsTotalAbilityOfSixToDrawBattleDestiny() {
        // abilities 2 + 2 + 1, then 6
        assertEquals(0, DarkSideDraws("commander", "curse", "luke2"));
        assertEquals(1, DarkSideDraws("vader"));
    }
}
