package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Sai'torr Kal Fas */
public class Card_601_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("pistol", "1_154"); // Han's Heavy Blaster Pistol
                    put("blaster", "1_152"); // Blaster
                    put("trooper", "1_28"); // Rebel Trooper
                    put("card", "601_58"); // Sai'torr Kal Fas
                }},
                new HashMap<>() {{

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
    public void SaitorrKalFasStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sai'torr Kal Fas", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    private VirtualTableScenario DeployCharacter(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(7);
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("pistol"), scn.GetLSCard("blaster"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        return scn;
    }
    @Test
    public void SaitorrKalFasMayDeployMatchingWeaponOnUniqueCharacterJustDeployed() {
        var scn = DeployCharacter("han");
        for (int i = 0; i < 30 && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("pistol"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetLSCard("pistol")));
    }
    @Test
    public void SaitorrKalFasDoesNotWorkForNonuniqueCharacter() {
        var scn = DeployCharacter("trooper");
        while (scn.GetCurrentDecision().getText().contains("esponses")) {
            if (scn.GetDecidingPlayer().equals(scn.LS)) assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
    }
}
