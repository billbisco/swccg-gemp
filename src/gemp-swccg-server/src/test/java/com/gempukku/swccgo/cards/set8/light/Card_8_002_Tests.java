package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "8_2");
                    put("lumat", "8_21");
                    put("wuta", "8_33");
                    put("forest", "8_69");
                    put("xwing", "1_143");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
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
    public void ChewbaccaOfKashyyykStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chewie").getBlueprint();

        assertEquals("Chewbacca Of Kashyyyk", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private int forceUsedToDeployAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var chewie = scn.GetLSCard("chewie");

        scn.MoveCardsToLSHand(chewie);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(chewie);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ChewbaccaOfKashyyykDeploysForTwoLessOnEndorOnly() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        assertEquals(4, forceUsedToDeployAt(scn, forest));

        var scn2 = GetScenario();
        scn2.StartGame();
        assertEquals(6, forceUsedToDeployAt(scn2, scn2.GetLSStartingLocation()));
    }

    @Test
    public void ChewbaccaOfKashyyykAddsTwoToPowerOfWhatHePilots() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, xwing);
        scn.BoardAsPilot(xwing, chewie);
        assertEquals(3 + 2, scn.GetPower(xwing));
    }

    @Test
    public void ChewbaccaOfKashyyykDeploysLumatAndWutaFreeFromReserveDeckWhileOnEndor() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var lumat = scn.GetLSCard("lumat");
        var wuta = scn.GetLSCard("wuta");
        var forest = scn.GetLSCard("forest");

        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, chewie);
        scn.MoveCardsToBottomOfLSReserveDeck(lumat, wuta);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(chewie));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(chewie, "Deploy Lumat or Wuta");
        scn.LSChooseCard(lumat);
        scn.PassAllResponses();
        assertAtLocation(forest, lumat);
        scn.DSPass();
        scn.LSUseCardAction(chewie, "Deploy Lumat or Wuta");
        scn.LSChooseCard(wuta);
        scn.PassAllResponses();
        assertAtLocation(forest, wuta);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void ChewbaccaOfKashyyykDoesNotDeployEwoksAwayFromEndor() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var lumat = scn.GetLSCard("lumat");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), chewie);
        scn.MoveCardsToBottomOfLSReserveDeck(lumat);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(chewie));
    }

    private boolean isHitByDestinyThree(VirtualTableScenario scn, boolean roar) {
        var chewie = scn.GetLSCard("chewie");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, chewie, trooper);
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(2);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(chewie);
        scn.PassForceUseResponses();
        if (roar) {
            scn.LSUseCardAction(chewie, "Roar");
        }
        scn.PassAllResponses();
        return chewie.isHit();
    }

    @Test
    public void ChewbaccaOfKashyyykMayRoarForDefenseValueOfFourWhenTargetedByWeapon() {
        var scn = GetScenario();
        assertFalse(isHitByDestinyThree(scn, true));
        assertTrue(isHitByDestinyThree(GetScenario(), false));
    }
}
