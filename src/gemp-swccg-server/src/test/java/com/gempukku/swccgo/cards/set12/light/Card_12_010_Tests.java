package com.gempukku.swccgo.cards.set12.light;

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

import static org.junit.Assert.assertEquals;

public class Card_12_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mundi", "12_10");
                    put("chamber", "12_76");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("dungeon", "6_164");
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
    public void KiAdiMundiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mundi").getBlueprint();

        assertEquals("Ki-Adi-Mundi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    private int forceUsedToDeployTo(VirtualTableScenario scn, PhysicalCardImpl site) {
        var mundi = scn.GetLSCard("mundi");
        var chamber = scn.GetLSCard("chamber");

        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLSHand(mundi);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(mundi);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void KiAdiMundiDeploysForThreeMoreExceptToJediCouncilChamberWhereHeIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var mundi = scn.GetLSCard("mundi");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        assertEquals(5, forceUsedToDeployTo(scn, chamber));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), mundi), scn.epsilon);

        var scn2 = GetScenario();
        scn2.StartGame();
        assertEquals(8, forceUsedToDeployTo(scn2, scn2.GetLSStartingLocation()));
        assertEquals(0, scn2.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn2.gameState(), scn2.GetLSCard("mundi")), scn2.epsilon);
    }

    private int cardsLostWhenBattleIsInitiatedAtHisSite(VirtualTableScenario scn, PhysicalCardImpl site) {
        var mundi = scn.GetLSCard("mundi");
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.MoveCardsToLocation(site, mundi, trooper, stormtrooper);
        scn.DSActivateForceCheat(1);
        scn.SkipToDSTurn(Phase.BATTLE);
        int lost = scn.GetDSLostPileCount();
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void KiAdiMundiMakesOpponentLoseTopCardOfReserveDeckWhenInitiatingBattleWhereHeIsAtBattleground() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1, cardsLostWhenBattleIsInitiatedAtHisSite(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void KiAdiMundiDoesNothingAtNonbattleground() {
        var scn = GetScenario();
        var dungeon = scn.GetDSCard("dungeon");

        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        assertEquals(0, cardsLostWhenBattleIsInitiatedAtHisSite(scn, dungeon));
    }
}
