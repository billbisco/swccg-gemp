package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_219_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("temple", "219_41");
                    put("ezra", "210_14");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void LothalJediTempleStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("temple").getBlueprint();
        assertEquals("Lothal: Jedi Temple", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.DARK_FORCE, Icon.EXTERIOR_SITE, Icon.PLANET, Icon.VIRTUAL_SET_19)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int TrooperDeployCost(boolean lightOccupies) {
        var scn = GetScenario();
        var temple = scn.GetLSCard("temple");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(temple);
        if (lightOccupies) scn.MoveCardsToLocation(temple, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(temple);
        scn.PassAllResponses();
        assertAtLocation(temple, trooper);
        return force - scn.GetDSForcePileCount();
    }

    // A Stormtrooper deploys for 1.
    @Test
    public void LothalJediTempleOpponentsCharacterDeploysPlusTwoUnlessYouOccupy() {
        assertEquals(1 + 2, TrooperDeployCost(false));
    }

    @Test
    public void LothalJediTempleOpponentsCharacterDeploysNormallyIfYouOccupy() {
        assertEquals(1, TrooperDeployCost(true));
    }

    @Test
    public void LothalJediTempleEzraDeploysMinusOneHere() {
        var scn = GetScenario();
        var temple = scn.GetLSCard("temple");
        var ezra = scn.GetLSCard("ezra");
        scn.StartGame();
        scn.MoveLocationToTable(temple);
        scn.MoveCardsToLSHand(ezra);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(ezra);
        scn.LSChooseCard(temple);
        scn.PassAllResponses();
        assertAtLocation(temple, ezra);
        assertEquals(4 - 1, force - scn.GetLSForcePileCount());
    }
}
