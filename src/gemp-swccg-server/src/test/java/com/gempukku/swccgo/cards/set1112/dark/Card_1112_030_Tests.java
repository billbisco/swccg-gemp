package com.gempukku.swccgo.cards.set1112.dark;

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

public class Card_1112_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("saber", "1112_30");
                    put("aurra", "1112_24");
                    put("trooper", "1_194");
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
    public void DarkJediLightsaberStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Dark Jedi Lightsaber", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DarkJediLightsaberDeploysOnAurraAndNotOnATrooper() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var aurra = scn.GetDSCard("aurra");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, aurra, trooper);
        scn.MoveCardsToDSHand(saber);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(saber));
        scn.DSDeployCard(saber);
        assertTrue(scn.DSHasCardChoiceAvailable(aurra));
        assertFalse(scn.DSHasCardChoiceAvailable(trooper));
    }

    private boolean HitsLuke(boolean jediPresent, int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("aurra"), scn.GetLSCard("luke"));
        if (jediPresent)
            scn.MoveCardsToLocation(site, scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetDSCard("aurra"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(scn.GetLSCard("luke").isHit() ? 0 : 7, scn.GetForfeit(scn.GetLSCard("luke")));
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void DarkJediLightsaberDrawsTwoDestinyAndResetsForfeit() {
        assertTrue(HitsLuke(false, 2, 3));
        assertFalse(HitsLuke(false, 2, 2));
    }

    @Test
    public void DarkJediLightsaberAddsNumberOfJediPresent() {
        assertTrue(HitsLuke(true, 2, 2));
        assertFalse(HitsLuke(true, 1, 2));
    }

    private VirtualTableScenario ForceDrain(boolean episodeOneSite) {
        var scn = GetScenario();
        scn.StartGame();
        var site = episodeOneSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("aurra"));
        scn.AttachCardsTo(scn.GetDSCard("aurra"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn) {
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("saber"), "Add 1 to Force drain"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void DarkJediLightsaberMayAddOneToForceDrainAtEpisodeOneSite() {
        var scn = ForceDrain(true);
        assertTrue(Offered(scn));
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void DarkJediLightsaberDoesNotAddToForceDrainAtOtherSite() {
        assertFalse(Offered(ForceDrain(false)));
    }
}
