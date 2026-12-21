/*
 * Copyright 2012 The ASN1bean Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */
package com.beanit.asn1bean.ber;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.beanit.asn1bean.ber.types.BerBitString;
import com.beanit.asn1bean.ber.types.BerObjectIdentifier;
import com.beanit.asn1bean.ber.types.BerOctetString;
import com.beanit.asn1bean.ber.types.BerReal;
import com.beanit.asn1bean.ber.types.BerUtcTime;
import com.beanit.asn1bean.ber.types.string.BerVisibleString;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.junit.jupiter.api.Test;

public class BerInvalidLengthTest {

  private static void assertRejected(ThrowingDecode decoder, byte[] encoded) {
    assertThrows(IOException.class, () -> decoder.decode(new ByteArrayInputStream(encoded)));
  }

  @Test
  public void indefiniteLengthIsRejectedForPrimitiveTypes() {
    assertRejected(is -> new BerBitString().decode(is), new byte[] {0x03, (byte) 0x80});
    assertRejected(is -> new BerObjectIdentifier().decode(is), new byte[] {0x06, (byte) 0x80});
    assertRejected(is -> new BerVisibleString().decode(is), new byte[] {0x1a, (byte) 0x80});
    assertRejected(is -> new BerUtcTime().decode(is), new byte[] {0x17, (byte) 0x80});
    assertRejected(is -> new BerOctetString().decode(is), new byte[] {0x04, (byte) 0x80});
    assertRejected(is -> new BerReal().decode(is), new byte[] {0x09, (byte) 0x80});
  }

  @Test
  public void zeroLengthBitStringIsRejected() {
    assertRejected(is -> new BerBitString().decode(is), new byte[] {0x03, 0x00});
  }

  @Test
  public void lengthExceedingIntegerRangeIsRejected() {
    byte[] encoded = new byte[] {(byte) 0x84, (byte) 0xff, (byte) 0xff, (byte) 0xff, (byte) 0xff};
    assertThrows(
        IOException.class, () -> new BerLength().decode(new ByteArrayInputStream(encoded)));
    assertThrows(
        IOException.class,
        () ->
            new BerLength().decode(new ByteArrayInputStream(encoded), new ByteArrayOutputStream()));
  }

  private interface ThrowingDecode {
    int decode(java.io.InputStream is) throws IOException;
  }
}
