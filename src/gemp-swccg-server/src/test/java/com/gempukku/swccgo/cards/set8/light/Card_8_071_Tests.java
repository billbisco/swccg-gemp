package com.gempukku.swccgo.cards.set8.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_8_071_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hut", "8_71");
                    put("chirpa", "8_3");
                    put("spearman", "8_12");
                    put("forest", "8_69");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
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
    public void ChiefChirpasHutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hut").getBlueprint();

        assertEquals("Endor: Chief Chirpa's Hut", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("Your Ewoks are deploy -1 here. Chief Chirpa deploys free here.", card.getLocationLightSideGameText());
        assertEquals("If you control Chief Chirpa's Hut, Ewoks at Endor sites are forfeit -1.", card.getLocationDarkSideGameText());
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    @Test
    public void ChiefChirpasHutMakesEwoksDeployOneLessAndChiefChirpaFreeHere() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");
        var chirpa = scn.GetLSCard("chirpa");
        var spearman = scn.GetLSCard("spearman");

        scn.StartGame();
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLSHand(chirpa, spearman);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(chirpa);
        scn.LSChooseCard(hut);
        scn.PassAllResponses();
        assertAtLocation(hut, chirpa);
        assertEquals(force, scn.GetLSForcePileCount());
        scn.DSPass();
        scn.LSDeployCard(spearman);
        scn.LSChooseCard(hut);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void ChiefChirpasHutMakesEwoksAtEndorSitesForfeitMinusOneWhileDarkSideControlsIt() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");
        var forest = scn.GetLSCard("forest");
        var spearman = scn.GetLSCard("spearman");
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(hut);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, spearman, trooper);
        float forfeit = Forfeit(scn, spearman);
        scn.MoveCardsToLocation(hut, stormtrooper);
        assertEquals(forfeit - 1, Forfeit(scn, spearman), scn.epsilon);
        assertEquals(2, Forfeit(scn, trooper), scn.epsilon);
    }
}
