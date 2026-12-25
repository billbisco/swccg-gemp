package com.gempukku.swccgo.cards.set200.dark;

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

public class Card_200_142_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("saber", "200_142");
                    put("dooku", "200_76");
                    put("ventress", "221_8");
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
    public void DookusLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Dooku's Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void DookusLightsaberDeploysOnDookuOrSeparatistOfAbilityMoreThanFour() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var dooku = scn.GetDSCard("dooku");
        var ventress = scn.GetDSCard("ventress");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, dooku, ventress, vader);
        scn.MoveCardsToDSHand(saber);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(saber);
        assertTrue(scn.DSHasCardChoicesAvailable(dooku, ventress));
        assertTrue(scn.DSHasCardChoiceNotAvailable(vader));
        scn.DSChooseCard(dooku);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dooku, saber));
    }

    @Test
    public void DookusLightsaberMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var dooku = scn.GetDSCard("dooku");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, dooku);
        scn.AttachCardsTo(dooku, saber);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.LSPass();
        scn.DSUseCardAction(saber);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(2, scn.GetForceDrainTotal());
    }

    /** Dooku swings at Luke (defense value 4) with two draws. */
    private VirtualTableScenario SwingAtLuke(int first, int second) {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");
        var dooku = scn.GetDSCard("dooku");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, dooku, luke);
        scn.AttachCardsTo(dooku, saber);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(first);
        scn.PrepareDSDestiny(second);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void DookusLightsaberHitsCharacterAndMakesForfeitZeroWhenTotalDestinyExceedsDefenseValue() {
        var scn = SwingAtLuke(2, 3);
        var luke = scn.GetLSCard("luke");
        assertTrue(luke.isHit());
        assertEquals(0, scn.GetForfeit(luke));
    }

    @Test
    public void DookusLightsaberMissesWhenTotalDestinyEqualsDefenseValue() {
        var scn = SwingAtLuke(1, 3);
        assertFalse(scn.GetLSCard("luke").isHit());
    }
}
