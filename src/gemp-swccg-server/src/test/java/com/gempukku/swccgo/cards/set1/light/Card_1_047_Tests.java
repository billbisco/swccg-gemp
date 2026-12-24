package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("demotion", "1_47");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("emperor", "9_109");
                    put("trooper", "1_194");
                    put("motti", "1_164");
                    put("alien", "6_103");
                    put("praji", "1_167");
                    put("ship", "1_301");
                    put("dantooine", "1_282");
                }},
                40, 40,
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
    public void DemotionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("demotion").getBlueprint();

        assertEquals("Demotion", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    @Test
    public void DemotionDeploysForTwoOnImperialsOtherThanVaderEmperorAndStormtroopers() {
        var scn = GetScenario();
        var demotion = scn.GetLSCard("demotion");
        var vader = scn.GetDSCard("vader");
        var emperor = scn.GetDSCard("emperor");
        var trooper = scn.GetDSCard("trooper");
        var motti = scn.GetDSCard("motti");
        var alien = scn.GetDSCard("alien");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, emperor, trooper, motti, alien);
        scn.MoveCardsToLSHand(demotion);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(demotion);
        assertTrue(scn.LSHasCardChoiceAvailable(motti));
        assertTrue(scn.LSHasCardChoicesNotAvailable(vader, emperor, trooper, alien));
        scn.LSChooseCard(motti);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(motti, demotion));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void DemotionMakesTheImperialPowerMinusTwoWithoutGameText() {
        var scn = GetScenario();
        var demotion = scn.GetLSCard("demotion");
        var praji = scn.GetDSCard("praji");
        var ship = scn.GetDSCard("ship");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, ship);
        int power = scn.GetPower(ship);
        scn.BoardAsPilot(ship, praji);
        assertEquals(power + 2, scn.GetPower(ship));
        scn.AttachCardsTo(praji, demotion);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(power, scn.GetPower(ship)); //"adds 2 to power of anything he pilots" is canceled
        assertTrue(praji.isGameTextCanceled());
    }

    @Test
    public void DemotionTakesTwoPowerFromTheImperial() {
        var scn = GetScenario();
        var demotion = scn.GetLSCard("demotion");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), motti);
        int before = scn.GetPower(motti);
        scn.AttachCardsTo(motti, demotion);
        assertEquals(before - 2, scn.GetPower(motti));
    }
}
