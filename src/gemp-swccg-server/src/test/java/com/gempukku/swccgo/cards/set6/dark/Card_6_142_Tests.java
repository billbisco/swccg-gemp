package com.gempukku.swccgo.cards.set6.dark;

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

public class Card_6_142_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("jungle", "1_137");
                }},
                new HashMap<>() {{
                    put("adiss", "6_142");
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
    public void CaneAdissStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("adiss").getBlueprint();

        assertEquals("Cane Adiss", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CaneAdissDeploysWhereOpponentJustInitiatedForceDrain() {
        var scn = GetScenario();
        var adiss = scn.GetDSCard("adiss");
        var luke = scn.GetLSCard("luke");
        var market = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(market, luke);
        scn.MoveCardsToDSHand(adiss);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(market);
        scn.DSDeployCard(adiss);
        scn.DSChooseCard(market);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(market, adiss));
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
    }

    private boolean stormtrooperMayDeployToYavin4Jungle(VirtualTableScenario scn, boolean withCaneAdiss) {
        var adiss = scn.GetDSCard("adiss");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var jungle = scn.GetLSCard("jungle");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        if (withCaneAdiss) {
            scn.AttachCardsTo(jungle, adiss);
        }
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(stormtrooper);
        return scn.DSHasCardChoiceAvailable(jungle);
    }

    @Test
    public void CaneAdissLetsYourCharactersDeployThereRegardlessOfPresence() {
        var scn = GetScenario();
        //Yavin 4: Jungle has no Dark Side icon
        assertTrue(stormtrooperMayDeployToYavin4Jungle(scn, true));
        assertFalse(stormtrooperMayDeployToYavin4Jungle(GetScenario(), false));
    }
}
