package com.gempukku.swccgo.cards.set7.dark;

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

public class Card_7_182_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("luke", "1_19");
                    put("ls_jawa", "1_12");
                }},
                new HashMap<>() {{
                    put("jabba", "7_182");
                    put("guard", "6_105");
                    put("bossk", "4_92");
                    put("trooper", "1_194");
                    put("chamber", "6_162");
                    put("dungeon", "6_164");
                    put("scum", "6_149");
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
    public void JabbaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jabba").getBlueprint();

        assertEquals("Jabba", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GANGSTER);
            add(Keyword.LEADER);
        }});
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    @Test
    public void JabbaUsesOneExtraForceToMoveByLandspeed() {
        var scn = GetScenario();
        var jabba = scn.GetDSCard("jabba");
        var trooper = scn.GetDSCard("trooper");
        var chamber = scn.GetDSCard("chamber");
        var dungeon = scn.GetDSCard("dungeon");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLocation(chamber, jabba, trooper);
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(jabba, dungeon);
        scn.PassAllResponses();
        assertAtLocation(dungeon, jabba);
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSMoveCard(trooper, dungeon);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void JabbaMakesYourAliensDeployOneLessToSameLocationOnly() {
        var scn = GetScenario();
        var jabba = scn.GetDSCard("jabba");
        var bossk = scn.GetDSCard("bossk");
        var trooper = scn.GetDSCard("trooper");
        var guard = scn.GetDSCard("guard");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, jabba);
        scn.MoveCardsToDSHand(bossk, trooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(6);
        int force = scn.GetDSForcePileCount();

        //test1: Bossk (deploy 4) for 3
        scn.DSDeployCard(bossk);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test1

        //test2: a non-alien at full price
        scn.LSPass();
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void JabbaDoesNotReduceDeployOfAliensToOtherLocations() {
        var scn = GetScenario();
        var jabba = scn.GetDSCard("jabba");
        var bossk = scn.GetDSCard("bossk");
        var other = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba);
        scn.MoveCardsToDSHand(bossk);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(6);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(bossk);
        scn.DSChooseCard(other);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void JabbaAddsTwoToForfeitOfYourNonuniqueAliensOnlyWhileAtAudienceChamber() {
        var scn = GetScenario();
        var jabba = scn.GetDSCard("jabba");
        var bossk = scn.GetDSCard("bossk");
        var trooper = scn.GetDSCard("trooper");
        var guard = scn.GetDSCard("guard");
        var chamber = scn.GetDSCard("chamber");
        var ls_jawa = scn.GetLSCard("ls_jawa");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(site, jabba, guard, bossk, trooper, ls_jawa);
        //test1: elsewhere
        assertEquals(1, Forfeit(scn, guard), scn.epsilon); //test1

        //test2: at Audience Chamber, wherever the aliens are
        scn.MoveCardsToLocation(chamber, jabba);
        assertEquals(3, Forfeit(scn, guard), scn.epsilon); //test2
        assertEquals(3, Forfeit(scn, bossk), scn.epsilon); //test2
        assertEquals(2, Forfeit(scn, trooper), scn.epsilon); //test2
        assertEquals(1, Forfeit(scn, ls_jawa), scn.epsilon); //test2
    }

    @Test
    public void JabbaMakesScumAndVillainyImmuneToAlterOnlyWhileAtAudienceChamber() {
        var scn = GetScenario();
        var jabba = scn.GetDSCard("jabba");
        var chamber = scn.GetDSCard("chamber");
        var scum = scn.GetDSCard("scum");
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, scum);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        assertTrue(scn.LSCardPlayAvailable(alter));

        scn.MoveCardsToLocation(chamber, jabba);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(alter));
    }

    @Test
    public void JabbaIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var jabba = scn.GetDSCard("jabba");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jabba);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), jabba), scn.epsilon);
    }
}
