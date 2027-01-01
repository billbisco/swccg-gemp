package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cane Adiss */
public class Card_6_142o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("jungle", "1_137"); // Yavin 4: Jungle
                }},
                new HashMap<>() {{
                    put("card", "6_142o"); // Cane Adiss
                    put("trooper", "1_194"); // Stormtrooper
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
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cane Adiss", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CaneAdissDeploysWhereOpponentJustInitiatedForceDrain() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke);
        scn.MoveCardsToDSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        scn.DSDeployCard(card);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dsSite, card));
    }

    @Test
    public void CaneAdissLetsDarkSideCharacterDeployWithoutPresenceOrIcons() {
        var scn = GetScenario();


        assertTrue(TrooperMayDeployToJungle(scn, true));
    }

    @Test
    public void CaneAdissCharacterMayNotDeployThereWithoutIt() {
        var scn = GetScenario();


        assertFalse(TrooperMayDeployToJungle(scn, false));
    }

    private boolean TrooperMayDeployToJungle(VirtualTableScenario scn, boolean withCaneAdiss) {
        var jungle = scn.GetLSCard("jungle");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        if (withCaneAdiss)
            scn.AttachCardsTo(jungle, scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(trooper);
        return scn.DSHasCardChoiceAvailable(jungle);
    }
}
